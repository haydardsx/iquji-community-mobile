import { createRequire } from 'node:module';
import { defineConfig } from '@rspress/core';

const require = createRequire(import.meta.url);
const origin = 'https://community-mobile.iquji.com';

export default defineConfig({
  root: 'docs',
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
  description: 'Minimalist glassmorphic Compose Multiplatform UI components and modular foundations for Android and iOS.',
  lang: 'en',
  route: { localeRedirect: 'never' },
  builderConfig: {
    resolve: { alias: { flexsearch$: require.resolve('flexsearch') } },
  },
  locales: [
    {
      lang: 'en',
      label: 'English',
      description: 'Minimalist glassmorphic Compose Multiplatform UI components and modular foundation libraries.',
    },
    {
      lang: 'zh',
      label: '简体中文',
      description: '面向 Android 与 iOS 的 Compose Multiplatform 极简毛玻璃界面组件与零 Material 基础模块。',
    },
  ],
  llms: false,
  webMcp: false,
});
