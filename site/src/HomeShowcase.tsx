import { useState } from 'react';
import {
  COMPONENT_CATEGORIES,
  MOBILE_COMPONENTS,
  MOBILE_MODULES,
  type MobileCategoryId,
} from './catalog';
import PhoneStage from './PhoneStage';

export default function HomeShowcase({ language }: { language: 'en' | 'zh' }) {
  const zh = language === 'zh';
  const base = zh ? '/zh/' : '/';
  const [category, setCategory] = useState<MobileCategoryId | 'all'>('all');

  const visibleCategories =
    category === 'all'
      ? COMPONENT_CATEGORIES
      : COMPONENT_CATEGORIES.filter((item) => item.id === category);

  return (
    <main className="community-home" id="main-content">
      <section className="community-home__hero">
        <div className="community-home__intro">
          <h1>
            IQuji Community <span>Mobile</span>
          </h1>
          <p>
            {zh
              ? '面向 Android 10+ 与 iOS 16+ 的极简毛玻璃 Compose Multiplatform UI 组件库，以及零 Material 的平滑圆角、模糊、毛玻璃、主题与交互原语基础模块。'
              : 'Minimalist glassmorphic Compose Multiplatform UI components and zero-Material foundation modules (shape, blur, glass, theme, core) for Android 10+ and iOS 16+.'}
          </p>
          <div className="community-home__actions">
            <a
              className="community-home__button community-home__button--primary"
              href="#components"
            >
              {zh ? '浏览组件' : 'Browse components'}
              <span aria-hidden="true">↓</span>
            </a>
            <a className="community-home__button" href={`${base}ui`}>
              {zh ? '快速开始' : 'Get started'}
              <span aria-hidden="true">→</span>
            </a>
          </div>
        </div>

        <PhoneStage componentId="hero" language={language} showHeader={false} eager />
      </section>

      <section className="community-home__section" aria-labelledby="modules">
        <h2 id="modules">{zh ? '组件库与基础模块' : 'UI Modules'}</h2>
        <div className="community-home__packages">
          {MOBILE_MODULES.map((mod) => (
            <a
              className="community-home__package"
              href={`${base}${mod.slug}`}
              key={mod.id}
            >
              <span className="community-home__package-icon" aria-hidden="true">
                {mod.icon}
              </span>
              <div>
                <strong>{mod.slug === 'ui' ? 'mobile-component' : mod.id}</strong>
                <p>{zh ? mod.descZh : mod.descEn}</p>
              </div>
              <span className="community-home__link-icon" aria-hidden="true">→</span>
            </a>
          ))}
        </div>
      </section>

      <section className="community-home__section" aria-labelledby="components">
        <h2 id="components">{zh ? '组件目录' : 'Component catalog'}</h2>
        <div className="community-home__filters">
          <button
            type="button"
            className="community-home__filter-btn"
            aria-pressed={category === 'all'}
            onClick={() => setCategory('all')}
          >
            {zh ? '全部' : 'All'}
          </button>
          {COMPONENT_CATEGORIES.map((item) => (
            <button
              type="button"
              key={item.id}
              className="community-home__filter-btn"
              aria-pressed={category === item.id}
              onClick={() => setCategory(item.id)}
            >
              {zh ? item.labelZh : item.labelEn}
            </button>
          ))}
        </div>

        <div className="community-home__groups">
          {visibleCategories.map((cat) => (
            <section key={cat.id} className="community-home__group">
              <h3>{zh ? cat.labelZh : cat.labelEn}</h3>
              <ul>
                {MOBILE_COMPONENTS.filter((comp) => comp.category === cat.id).map((comp) => (
                  <li key={comp.id}>
                    <a href={`${base}ui/${comp.id}`}>
                      <span>{zh ? `${comp.nameZh} · ${comp.symbol}` : comp.symbol}</span>
                      <span aria-hidden="true">›</span>
                    </a>
                  </li>
                ))}
              </ul>
            </section>
          ))}
        </div>
      </section>
    </main>
  );
}
