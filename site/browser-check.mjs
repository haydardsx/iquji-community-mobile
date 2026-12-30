/** 在构建好的站点中验证外观切换、Compose 实际绘制和交互状态。 */
import assert from 'node:assert/strict';
import { once } from 'node:events';
import { createReadStream, statSync, readFileSync, readdirSync } from 'node:fs';
import { createServer } from 'node:http';
import { extname, resolve, sep } from 'node:path';
import { chromium } from 'playwright';
import { MOBILE_COMPONENTS } from './src/catalog.ts';

const root = resolve(import.meta.dirname, 'dist');
const { presets, components } = JSON.parse(readFileSync(resolve(root, 'design.json'), 'utf8'));
assert.deepEqual(components.map(c => c.id), MOBILE_COMPONENTS.map(c => c.id));
assert.equal(new Set(presets).size, 16);
const screens = readdirSync(resolve(import.meta.dirname, 'docs/en/examples'))
  .filter(file => file.endsWith('.mdx') && file !== 'index.mdx')
  .map(file => file.slice(0, -4));
const previews = [
  { id: 'hero', path: '/' },
  ...screens.map(name => ({ id: 'example-' + name, path: '/examples/' + name })),
  ...components,
];

const mime = {
  '.html': 'text/html; charset=utf-8', '.js': 'text/javascript', '.mjs': 'text/javascript',
  '.json': 'application/json', '.css': 'text/css', '.wasm': 'application/wasm', '.svg': 'image/svg+xml',
  '.otf': 'font/otf', '.woff2': 'font/woff2', '.png': 'image/png',
};
const server = createServer((req, res) => {
  const path = decodeURIComponent(new URL(req.url, 'http://127.0.0.1').pathname);
  const base = resolve(root, '.' + path);
  const file = [base, base + '.html', resolve(base, 'index.html')].find(
    name => name.startsWith(root + sep) && statSync(name, { throwIfNoEntry: false })?.isFile(),
  );
  if (!file) return res.writeHead(404).end();
  res.setHeader('Content-Type', mime[extname(file)] ?? 'application/octet-stream');
  res.setHeader('Cache-Control', 'max-age=3600');
  createReadStream(file).on('error', () => res.destroy()).pipe(res);
});

const errors = [];
const desktop = { width: 1780, height: 1500 };
const phone = 'iframe.phone-bezel__frame';
const menu = '#mobile-appearance';
const modeButton = mode => '#mobile-modes [data-mode="' + mode + '"]';
const presetButton = id => menu + ' [data-preset-id="' + id + '"]';
const preview = page => page.frameLocator(phone);

async function testPage(browser) {
  const page = await browser.newPage({ viewport: desktop, colorScheme: 'light', reducedMotion: 'reduce' });
  page.setDefaultTimeout(12000);
  const report = message => errors.push(page.url() + ' ' + message);
  page.on('pageerror', error => report(error.stack || error.message));
  page.on('console', msg => { if (msg.type() === 'error') report(msg.text()); });
  page.on('response', res => { if (res.status() >= 400) report(res.status() + ' ' + res.url()); });
  return page;
}

async function openPreview(page, path, id, lang = 'en') {
  await page.goto('http://127.0.0.1:' + server.address().port + path);
  const frame = page.locator(phone);
  await frame.waitFor();
  const query = new URL(await frame.getAttribute('src'), page.url()).searchParams;
  assert.equal(query.get('component'), id);
  assert.equal(query.get('lang'), lang);
  await preview(page).locator('html[data-applied-theme]').waitFor();
  await preview(page).locator('canvas').first().waitFor();
  await frame.evaluate(el => el.scrollIntoView({ block: 'center', behavior: 'instant' }));
}

async function checkTheme(page, preset, mode) {
  const theme = preset + '-' + mode;
  await preview(page).locator('html[data-applied-theme="' + theme + '"]').waitFor({ state: 'attached' });
  const state = await page.evaluate(() => {
    const doc = document.documentElement;
    const frame = document.querySelector('iframe.phone-bezel__frame');
    const inner = frame.contentDocument.documentElement;
    return {
      preset: doc.dataset.preset, dark: doc.classList.contains('rp-dark'),
      preview: frame.parentElement.dataset.previewTheme,
      outerOverflow: doc.scrollWidth - doc.clientWidth,
      innerOverflow: inner.scrollWidth - inner.clientWidth,
    };
  });
  assert.deepEqual(state, { preset, dark: mode === 'dark', preview: mode, outerOverflow: 0, innerOverflow: 0 }, theme);
}

// Compose 的 WebGL 缓冲区合成后会清空，截取屏幕上的画布内部，排除机框、状态栏和手势条。
async function checkPixels(page, mode, settled = false) {
  const box = await preview(page).locator('canvas').first().boundingBox();
  assert(box && box.width >= 250 && box.height >= 500, 'Empty or undersized canvas');
  const clip = { x: box.x + box.width * 0.07, y: box.y + box.height * 0.09,
    width: box.width * 0.86, height: box.height * 0.84 };
  assert(clip.y > 64 && clip.y + clip.height <= desktop.height, 'Canvas is outside the viewport');
  const panel = await page.locator(menu).boundingBox();
  assert(!panel || clip.x + clip.width <= panel.x || clip.y >= panel.y + panel.height, 'Canvas is obscured');
  const bytes = await page.screenshot({ clip });
  const { colors, mean } = await page.evaluate(async bytes => {
    const image = await createImageBitmap(new Blob([bytes], { type: 'image/png' }));
    const ctx = new OffscreenCanvas(image.width, image.height).getContext('2d');
    ctx.drawImage(image, 0, 0);
    image.close();
    const pixels = ctx.getImageData(0, 0, ctx.canvas.width, ctx.canvas.height).data;
    const colors = new Set(new Uint32Array(pixels.buffer)).size;
    let total = 0;
    for (let i = 0; i < pixels.length; i += 4) total += pixels[i] + pixels[i + 1] + pixels[i + 2];
    const mean = total / (pixels.length * 0.75);
    return { colors, mean };
  }, new Uint8Array(bytes));
  // 明暗过渡中途前景色和背景色可能相交，等待最长 295 ms 的过渡结束再确认。
  if (!settled && (colors <= 8 || (mode === 'dark') !== (mean < 128))) {
    await page.waitForTimeout(320);
    return checkPixels(page, mode, true);
  }
  assert(colors > 8, 'Canvas appears blank, colors=' + colors);
  assert(mode === 'dark' ? mean < 128 : mean >= 128, 'Unexpected ' + mode + ' canvas luminance ' + mean);
  return bytes;
}

async function matrix(page, { id, path }) {
  await openPreview(page, path, id);
  if (id !== 'hero') {
    await page.locator('.mobile-bar .mobile-sections [aria-current]').waitFor();
    await page.locator('.mobile-docs > .mobile-side [aria-current="page"]').waitFor();
  }
  await page.locator('.style-toggle').click();
  const buttons = page.locator(menu + ' [data-preset-id]');
  assert.deepEqual(await buttons.evaluateAll(items => items.map(el => el.dataset.presetId)), presets);
  const rendered = [];
  // 相邻预设交替切换模式，保证每次都发生可观察的变化。
  for (const [i, preset] of presets.entries()) {
    await page.locator(presetButton(preset)).click();
    await page.keyboard.press('Escape');
    for (const mode of i % 2 ? ['dark', 'light'] : ['light', 'dark']) {
      if (await page.locator(modeButton(mode)).getAttribute('aria-pressed') !== 'true') {
        await page.locator('.mode-options').click();
        await page.locator(modeButton(mode)).click();
      }
      await checkTheme(page, preset, mode);
      const pixels = await checkPixels(page, mode).catch(error => { throw new Error(preset + '-' + mode + ' ' + error.message); });
      assert(!rendered.some(previous => previous.equals(pixels)), 'Repeated canvas for ' + preset + '-' + mode);
      rendered.push(pixels);
    }
    if (i < presets.length - 1) await page.locator('.style-toggle').click();
  }
  console.log(id + ' ✓ ' + presets.length * 2);
}

async function examples(page) {
  const frame = preview(page);
  const click = async name => {
    await frame.getByRole('button', { name, exact: typeof name === 'string' }).click({ force: true });
    // 等待 Compose 处理指针事件并绘制下一帧，避免连续操作命中旧状态。
    await frame.locator('body').evaluate(() => new Promise(done => requestAnimationFrame(() => requestAnimationFrame(done))));
  };
  await openPreview(page, '/examples/form', 'example-form');
  await click('Create list');
  await frame.getByText('Enter a list name').waitFor();
  await frame.getByRole('textbox', { name: 'List name' }).click({ force: true });
  await page.keyboard.type('Summer', { delay: 40 });
  await click('Create list');
  await frame.getByText('Summer').waitFor();
  await click('Edit name');
  await click('Create list');
  await frame.getByText('Summer').waitFor();

  await openPreview(page, '/examples/library', 'example-library');
  await click(/^City of rain/);
  await click('Back to list');
  await frame.getByText('3 books').waitFor();

  await openPreview(page, '/examples/preferences', 'example-preferences');
  await click('Show time left');
  await frame.getByText('32% · 8 min left').waitFor();
  await click('Show progress');
  await click('Show time left');
  await frame.getByText('Hidden').waitFor();

  await openPreview(page, '/examples/search', 'example-search');
  await frame.getByRole('textbox').click({ force: true });
  await page.keyboard.type('Clay', { delay: 40 });
  await click('Free events only');
  await frame.getByText('No matching events').waitFor();
  await click('Clear filters');
  await click(/^Photo walk/);
  await frame.getByText('Meeting point').waitFor();
  await click('Back to results');

  await openPreview(page, '/examples/booking', 'example-booking');
  await click('14:00');
  await click('Add seat');
  await frame.getByText('¥240').waitFor();
  await click('Review booking');
  await frame.getByText('Start time').waitFor();
  await frame.getByText('14:00').waitFor();
  await click('Confirm booking');
  await click('Change booking');
  await frame.getByText('¥240').waitFor();

  await openPreview(page, '/examples/review', 'example-review');
  await click('Just right');
  await click('I would attend again');
  await click('Save feedback');
  await frame.getByText('Yes').waitFor();
  await click('Edit feedback');
  await click('Save feedback');
  await frame.getByText('Just right').waitFor();

  await openPreview(page, '/examples/packing', 'example-packing');
  await click('Camera');
  await frame.getByText('3 of 6 packed').waitFor();
  await click('Clear checks');
  await click('Cancel');
  await frame.getByText('3 of 6 packed').waitFor();
  await click('Clear checks');
  await click('Clear all');
  await frame.getByText('0 of 6 packed').waitFor();

  await openPreview(page, '/examples/inbox', 'example-inbox');
  await click(/^Workshop moved/);
  await frame.getByText('1 unread').waitFor();
  await click('Unread');
  await click('Mark all read');
  await frame.getByText('All caught up').waitFor();
  await click('Undo');
  await frame.getByRole('button', { name: /Trail update/ }).waitFor();

  await openPreview(page, '/examples/report', 'example-report');
  await click('Last week');
  await frame.getByText('180 min').waitFor();
  await frame.getByText('Goal reached').waitFor();
  await click('This week');
  await frame.getByText('140 min').waitFor();
  await page.locator('.guide-example__source summary').click();
  await page.locator('.guide-example__source[open] pre').filter({ hasText: 'fun ReadingReport(' }).waitFor();
  console.log('Interactive screen examples and linked Compose source ✓');
}

async function interactions(page) {
  await openPreview(page, '/ui/button', 'button');
  await checkTheme(page, 'iquji', 'light');
  // Compose 语义节点与画布重叠。将真实指针事件发送至语义节点的中心。
  const action = count => preview(page).getByRole('button', { name: 'Primary action (' + count + ')' });
  await action(0).click({ force: true });
  await action(1).waitFor();
  await page.locator('.style-toggle').click();
  await page.locator(presetButton('linear')).click();
  assert.equal(await page.locator(menu + ' [data-mode]').count(), 0);
  await page.locator(menu + ' [data-density="Compact"]').click();
  await page.locator(menu + ' [data-material="Glass"]').click();
  await page.locator('#mobile-radius').fill('3');
  await page.locator('#mobile-shadow').fill('0');
  await preview(page).locator('html[data-applied-preferences$="/true/0"]').waitFor();
  await page.locator('#mobile-shadow').fill('9');
  await page.locator('#mobile-accent').fill('#1188bb');
  const customized = preview(page).locator('html[data-applied-preferences^="Compact/Glass/3/"][data-applied-preferences$="/true/9"]');
  await customized.waitFor({ state: 'attached' });
  await page.getByRole('button', { name: 'Dark theme', exact: true }).click();
  await checkTheme(page, 'linear', 'dark');
  await action(1).waitFor();
  await page.keyboard.press('Escape');
  await page.locator(menu).waitFor({ state: 'hidden' });
  await page.reload();
  await checkTheme(page, 'linear', 'dark');
  await action(0).waitFor();
  await customized.waitFor({ state: 'attached' });
  await page.locator('.style-toggle').click();
  assert.equal(await page.locator('#mobile-accent').inputValue(), '#1188bb');
  assert.equal(await page.locator('#mobile-shadow').inputValue(), '9');
  await page.getByRole('button', { name: 'Use preset shadow' }).click();
  await preview(page).locator('html[data-applied-preferences^="Compact/Glass/3/"][data-applied-preferences$="/true/null"]').waitFor();
  await page.locator(menu + ' .style-head button').first().click();
  await checkTheme(page, 'iquji', 'dark');
  await preview(page).locator('html[data-applied-preferences="Standard/Minimal/null/null/true/null"]').waitFor();
  await page.locator(presetButton('linear')).click();
  await page.locator('.mode-options').click();
  await page.locator(modeButton('system')).click();
  await checkTheme(page, 'linear', 'light');
  await page.emulateMedia({ colorScheme: 'dark' });
  await checkTheme(page, 'linear', 'dark');
  await page.locator('.style-toggle').click();
  await page.locator(menu + ' .style-head button').first().click();
  await checkTheme(page, 'iquji', 'dark');
  assert.equal(await page.locator(modeButton('system')).getAttribute('aria-pressed'), 'true');
  await page.keyboard.press('Escape');
  await page.locator('.phone-mode-bar__btn').first().click();
  await checkTheme(page, 'iquji', 'light');
  await page.locator('.mobile-tools [aria-label="简体中文"]').click();
  await preview(page).locator('html[lang="zh-CN"]').waitFor();
  await checkTheme(page, 'iquji', 'light');
  await preview(page).getByRole('button', { name: '主要操作 (0)' }).waitFor();
  await page.setViewportSize({ width: 360, height: 800 });
  await page.locator('.mobile-menu').click();
  await page.locator('.mobile-drawer[open] .mobile-side [aria-current="page"]').waitFor();
  await page.locator('.mobile-drawer .mobile-side a[href*="/ui/stepper"]').click();
  await page.locator('.mobile-drawer').waitFor({ state: 'hidden' });
  await page.locator('[data-example="stepper"]').waitFor();
  await checkTheme(page, 'iquji', 'light');
  await page.locator('.style-toggle').click();
  await page.locator(presetButton('editorial')).click();
  await checkTheme(page, 'editorial', 'light');
  await page.keyboard.press('Escape');
  await page.locator('.guide-example__source summary').click();
  await page.locator('.guide-example__source[open] pre').first().waitFor();
  console.log('Navigation, state, reload, language and color modes ✓');
}

async function pickerAndAppearance(browser) {
  const page = await testPage(browser);
  const frame = preview(page);
  const button = name => frame.getByRole('button', { name, exact: true });
  const settle = () => frame.locator('body').evaluate(() => new Promise(
    done => requestAnimationFrame(() => requestAnimationFrame(done)),
  ));
  // 在未缩放的预览视口中校验触控面积和居中定位，不依赖外层手机壳的显示比例。
  const centered = async (name, previousWidth = 0, expand = true) => {
    await settle();
    const item = await button(name).elementHandle();
    await page.waitForFunction(({ el, previousWidth, expand }) => {
      const list = el.closest('[role=list]').getBoundingClientRect();
      const row = el.getBoundingClientRect();
      return (expand ? row.width > previousWidth : row.width < previousWidth) &&
        Math.abs(row.y + row.height / 2 - list.y - list.height / 2) <= 1;
    }, { el: item, previousWidth, expand });
    const { width, height } = await item.evaluate(el => el.getBoundingClientRect().toJSON());
    assert(height >= 48, name + ' target height ' + height);
    return width;
  };
  await openPreview(page, '/ui/wheel-picker', 'wheel-picker');
  await centered('Shanghai');
  await button('Edge').click({ force: true });
  let width = await centered('Edge');
  await page.locator('.style-toggle').click();
  await page.locator(menu + ' [data-material="Glass"]').click();
  for (const density of ['Compact', 'Standard', 'Relaxed']) {
    await page.locator(menu + ' [data-density="' + density + '"]').click();
    await frame.locator('html[data-applied-preferences^="' + density + '/Glass/"]').waitFor();
    width = await centered('Edge', width, density === 'Compact');
  }
  await page.keyboard.press('Escape');

  await openPreview(page, '/ui/option-picker-sheet', 'option-picker-sheet');
  // 给抽屉一个横屏高度，确认操作区不会被滚轮挤出窗口。
  await page.locator(phone).evaluate(el => { el.style.height = '340px'; });
  const trigger = button('Open option sheet (beta)');
  await page.waitForFunction(el => el.getBoundingClientRect().bottom <= 340, await trigger.elementHandle());
  const target = await trigger.boundingBox();
  await trigger.click({ force: true });
  const title = frame.getByRole('heading', { name: 'Release channel' });
  await title.click({ force: true });
  await centered('Beta');
  await button('Stable').click({ force: true });
  await centered('Stable');
  assert(await button('Confirm').evaluate(el => el.getBoundingClientRect().bottom <= innerHeight));
  await button('Confirm').click({ force: true });
  await title.waitFor({ state: 'hidden' });
  await settle();
  await page.mouse.click(target.x + target.width / 2, target.y + target.height / 2);
  await title.waitFor();
  await centered('Stable');
  await button('Cancel').click({ force: true });
  await title.waitFor({ state: 'hidden' });

  await openPreview(page, '/ui/glass', 'glass');
  await page.locator('.style-toggle').click();
  await page.locator(presetButton('liquid-glass')).click();
  await page.keyboard.press('Escape');
  await checkTheme(page, 'liquid-glass', 'light');
  await settle();
  const glass = await checkPixels(page, 'light');
  const cdp = await page.context().newCDPSession(page);
  await cdp.send('Emulation.setEmulatedMedia', { features: [
    { name: 'prefers-reduced-motion', value: 'reduce' },
    { name: 'prefers-reduced-transparency', value: 'reduce' },
  ] });
  // Chromium 的媒体模拟不保证派发透明度变化事件，重载后校验首次绘制。
  await openPreview(page, '/ui/glass', 'glass');
  await checkTheme(page, 'liquid-glass', 'light');
  await frame.locator('html[data-applied-preferences*="/false/"]').waitFor();
  await settle();
  assert(!glass.equals(await checkPixels(page, 'light')), 'Reduced transparency did not change the glass surface');
  await cdp.detach();
  await page.close();
  console.log('Wheel targets, density, material state, constrained sheet and reduced transparency ✓');
}

async function narrowScreens(browser) {
  const page = await testPage(browser);
  await page.setViewportSize({ width: 360, height: 800 });
  for (const { id, path } of previews) {
    await openPreview(page, '/zh' + path, id, 'zh');
    await checkTheme(page, 'iquji', 'light');
    const bounds = await page.locator('.phone-bezel').boundingBox();
    assert(bounds && bounds.x >= 0 && bounds.x + bounds.width <= 360, id + ' overflows on narrow screens');
  }
  await page.close();
  console.log(previews.length + ' narrow Chinese previews ✓');
}

const browser = await chromium.launch({ args: ['--enable-unsafe-swiftshader'] });
try {
  server.listen(0, '127.0.0.1');
  await once(server, 'listening');
  const sample = await testPage(browser);
  await examples(sample);
  await interactions(sample);
  await sample.close();
  await pickerAndAppearance(browser);
  const routes = [...previews];
  const checks = Array.from({ length: 4 }, async () => {
    const page = await testPage(browser);
    while (routes.length) {
      const route = routes.shift();
      try {
        await matrix(page, route);
      } catch (error) {
        errors.push(route.id + ' ' + error.message);
        console.error(errors.at(-1));
      }
    }
    await page.close();
  });
  await Promise.all([...checks, narrowScreens(browser)]);
  assert.equal(errors.length, 0, errors.join('\n'));
  console.log(previews.length * presets.length * 2 + ' live previews passed.');
} finally {
  await browser.close();
  server.close();
}
