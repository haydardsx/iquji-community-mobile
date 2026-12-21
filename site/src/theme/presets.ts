import { useEffect, useSyncExternalStore, useContext } from 'react';
import { ThemeContext } from '@rspress/core/runtime';
import colors from '../../.cache/preset-colors.json';

export const presets = [
  { id: 'iquji', en: 'iquji', zh: 'iquji' },
  { id: 'linear', en: 'Linear', zh: '线性风格' },
  { id: 'glassmorphism', en: 'Glassmorphism', zh: '玻璃拟态' },
  { id: 'liquid-glass', en: 'Liquid glass', zh: '液态玻璃' },
  { id: 'aurora', en: 'Aurora', zh: '极光风' },
  { id: 'claymorphism', en: 'Claymorphism', zh: '黏土拟态' },
  { id: 'neumorphism', en: 'Neumorphism', zh: '新拟态' },
  { id: 'cyberpunk', en: 'Cyberpunk', zh: '赛博朋克' },
  { id: 'pixel', en: 'Pixel', zh: '像素风' },
  { id: 'y2k', en: 'Y2K', zh: 'Y2K' },
  { id: 'hand-drawn', en: 'Hand-drawn', zh: '手绘风' },
  { id: 'dark-luxury', en: 'Dark luxury', zh: '暗色奢华' },
  { id: 'bento', en: 'Bento grid', zh: 'Bento 网格' },
  { id: 'neo-brutalism', en: 'Neo-brutalism', zh: '新粗野主义' },
  { id: 'swiss', en: 'Swiss', zh: '瑞士风格' },
  { id: 'editorial', en: 'Editorial', zh: '杂志风' },
] as const;

type Mode = 'light' | 'dark' | 'system';
export type Choice = typeof presets[number];
export type Preferences = {
  preset: Choice['id'];
  mode: Mode;
  density: 'Compact' | 'Standard' | 'Relaxed';
  material: 'Minimal' | 'Solid' | 'Frosted' | 'Glass';
  radius: number | null;
  shadow: number | null;
  accent: string | null;
};
export const defaults: Preferences = {
  preset: 'iquji', mode: 'system', density: 'Standard', material: 'Minimal', radius: null, shadow: null, accent: null,
};
export const presetDefaults = colors;
const key = 'community-mobile:appearance';
let saved: Preferences | undefined;
const listeners = new Set<() => void>();

function parse(raw: string | null): Preferences {
  try {
    const data = JSON.parse(raw ?? 'null');
    return {
      density: ['Compact', 'Relaxed'].includes(data?.density) ? data.density : 'Standard',
      material: ['Solid', 'Glass', 'Frosted'].includes(data?.material) ? data.material : 'Minimal',
      radius: Number.isInteger(data?.radius) && data.radius >= 0 && data.radius <= 24 ? data.radius : null,
      shadow: Number.isInteger(data?.shadow) && data.shadow >= 0 && data.shadow <= 10 ? data.shadow : null,
      accent: typeof data?.accent === 'string' && /^#[0-9a-f]{6}$/i.test(data.accent) ? data.accent : null,
      preset: presets.find(p => p.id === data?.preset)?.id ?? 'iquji',
      mode: data?.mode === 'dark' || data?.mode === 'light' ? data.mode : 'system',
    };
  } catch { return defaults; }
}
function read() {
  if (!saved) {
    try { saved = parse(localStorage.getItem(key)); }
    catch { saved = defaults; }
  }
  return saved;
}
function broadcast(value: Preferences) {
  saved = value;
  listeners.forEach(listener => listener());
}
export function setPreferences(change: Partial<Preferences>) {
  const value = { ...read(), ...change };
  try { localStorage.setItem(key, JSON.stringify(value)); } catch { /* 仅保持当前页偏好 */ }
  broadcast(value);
}
function storageChanged(event: StorageEvent) {
  if (event.key === key || event.key === null) broadcast(parse(event.newValue));
}
function subscribe(listener: () => void) {
  listeners.add(listener);
  if (listeners.size === 1) window.addEventListener('storage', storageChanged);
  return () => {
    listeners.delete(listener);
    if (!listeners.size) window.removeEventListener('storage', storageChanged);
  };
}
export function usePreferences() {
  return useSyncExternalStore(subscribe, read, () => defaults);
}
export function useSiteTheme() {
  const value = usePreferences();
  const { preset, mode, radius, shadow, accent, density, material } = value;
  const { theme, setTheme } = useContext(ThemeContext);
  useEffect(() => {
    const query = matchMedia('(prefers-color-scheme: dark)');
    const apply = () => {
      const next = mode === 'system' ? (query.matches ? 'dark' : 'light') : mode;
      const root = document.documentElement;
      Object.assign(root.dataset, { preset, density, material });
      root.style.setProperty('--iquji-radius', radius === null ? null : radius + 'px');
      root.style.setProperty('--doc-shadow', surfaceShadow(preset, shadow, next === 'dark'));
      root.style.setProperty('--iquji-action', accent);
      root.style.setProperty('--iquji-action-text', accent && luminance(accent) > 0.179 ? '#000' : '#fff');
      root.style.setProperty('--iquji-accent', accent && readableAccent(accent, next === 'dark', colors[preset]));
      if (next !== theme) setTheme?.(next);
    };
    apply();
    if (mode !== 'system') return;
    query.addEventListener('change', apply);
    return () => query.removeEventListener('change', apply);
  }, [mode, preset, theme, setTheme, radius, shadow, accent, density, material]);
  return value;
}

function surfaceShadow(preset: Choice['id'], intensity: number | null, dark: boolean) {
  if (intensity === null) return null;
  if (intensity === 0) return 'none';
  if (preset === 'pixel' || preset === 'neo-brutalism') {
    const shift = intensity * (preset === 'pixel' ? 0.6 : 0.8) + 'px';
    return shift + ' ' + shift + ' var(--iquji-ink)';
  }
  const opacity = (dark ? 0.055 : 0.016) * intensity;
  return '0 ' + intensity * 0.8 + 'px ' + intensity * 2 + 'px rgb(0 0 0 / ' + opacity + ')';
}

function channels(hex: string) {
  return [1, 3, 5].map(i => parseInt(hex.slice(i, i + 2), 16));
}

function luminance(hex: string) {
  return channels(hex).reduce((sum, n, i) => {
    const s = n / 255;
    return sum + [0.2126, 0.7152, 0.0722][i] * (s <= 0.04045 ? s / 12.92 : ((s + 0.055) / 1.055) ** 2.4);
  }, 0);
}

// 自定义填色保持原值，文字与焦点在最不利背景上单独调整明度。
function readableAccent(hex: string, dark: boolean, palette: typeof colors[keyof typeof colors]) {
  const surface = dark ? Math.max(luminance(palette.raised), luminance(palette.night)) : luminance(palette.paper);
  const rgb = channels(hex);
  for (let step = 0; step <= 40; step++) {
    const candidate = '#' + rgb.map(n =>
      Math.round(n + ((dark ? 255 : 0) - n) * step / 40).toString(16).padStart(2, '0')).join('');
    const ratio = (luminance(candidate) + 0.05) / (surface + 0.05);
    if ((dark ? ratio : 1 / ratio) >= 5.6) return candidate;
  }
  return dark ? '#fff' : '#000';
}

// 站点和缩略预览均读取原生主题的语义色。
export const presetStyles = presets.map(({ id }) => {
  const { action, paper, ink, night, raised, bright, radius } = colors[id];
  const selector = ':root[data-preset="' + id + '"]';
  return `
    ${selector}, .sample[data-style="${id}"] {
      --iquji-accent:${action}; --iquji-action:${action}; --iquji-ink:${ink};
      --iquji-canvas:${paper}; --iquji-surface:color-mix(in srgb,${paper} 30%,white);
      --iquji-radius:${radius}px;
    }
    ${selector}.rp-dark, .rp-dark .sample[data-style="${id}"] {
      --iquji-accent:${bright}; --iquji-ink:#f5f5f6;
      --iquji-canvas:${night}; --iquji-surface:${raised};
    }`;
}).join('');
