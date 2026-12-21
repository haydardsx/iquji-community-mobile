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
export type Preferences = { preset: Choice['id']; mode: Mode };
export const defaults: Preferences = { preset: 'iquji', mode: 'system' };
const key = 'community-mobile:appearance';
let saved: Preferences | undefined;
const listeners = new Set<() => void>();

function parse(raw: string | null): Preferences {
  try {
    const data = JSON.parse(raw ?? 'null');
    return {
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
  const { preset, mode } = usePreferences();
  const { theme, setTheme } = useContext(ThemeContext);
  useEffect(() => {
    const query = matchMedia('(prefers-color-scheme: dark)');
    const apply = () => {
      const next = mode === 'system' ? (query.matches ? 'dark' : 'light') : mode;
      document.documentElement.dataset.preset = preset;
      if (next !== theme) setTheme?.(next);
    };
    apply();
    if (mode !== 'system') return;
    query.addEventListener('change', apply);
    return () => query.removeEventListener('change', apply);
  }, [mode, preset, theme, setTheme]);
  return { preset, mode };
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
