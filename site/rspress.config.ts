import { createRequire } from 'node:module';
import { defineConfig } from '@rspress/core';

const require = createRequire(import.meta.url);
const origin = 'https://community-mobile.iquji.com';

export default defineConfig({
  root: 'docs',
  themeDir: 'src/theme',
  globalStyles: require.resolve('./theme.css'),
  siteOrigin: origin,
  sitemap: { siteUrl: origin },
  icon: '/favicon.svg',
  logo: { light: '/favicon.svg', dark: '/favicon.svg', width: 28, height: 28 },
  logoText: 'IQuji Community Mobile',
  head: [
    (route) => ['link', { rel: 'canonical', href: new URL(route.routePath, origin).href }],
  ],
  outDir: 'dist',
  title: 'IQuji Community Mobile',
  description: 'Compose Multiplatform components, design tokens and 16 styles for Android and iOS.',
  lang: 'en',
  route: { localeRedirect: 'never' },
  builderConfig: {
    html: {
      tags: [{
        tag: 'script', head: true, append: false,
        children: `(() => { const root = document.documentElement; root.dataset.preset = 'iquji';
          try {
            const saved = JSON.parse(localStorage.getItem('community-mobile:appearance'));
            if (saved && /^[a-z0-9-]+$/.test(saved.preset)) root.dataset.preset = saved.preset;
            const mode = ['light','dark'].includes(saved?.mode) ? saved.mode : 'auto';
            const dark = mode === 'auto' ? matchMedia('(prefers-color-scheme: dark)').matches : mode === 'dark';
            root.classList.toggle('dark', dark);
            root.classList.toggle('rp-dark', dark);
            root.style.colorScheme = dark ? 'dark' : 'light';
            localStorage.setItem('rspress-theme-appearance', mode);
          } catch {} })();`,
      }],
    },
    resolve: { alias: { flexsearch$: require.resolve('flexsearch') } },
  },
  locales: [
    {
      lang: 'en',
      label: 'English',
      description: 'Compose Multiplatform components, design tokens and 16 styles for Android and iOS.',
    },
    {
      lang: 'zh',
      label: '简体中文',
      description: '面向 Android 与 iOS 的 Compose Multiplatform 组件、设计令牌与 16 种风格。',
    },
  ],
  llms: false,
  webMcp: false,
});
