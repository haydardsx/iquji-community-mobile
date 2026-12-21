import { useLang, useLocation } from '@rspress/core/runtime';
import { DocContent, Link, Search, type DocLayoutProps } from '@rspress/core/theme-original';
import { useEffect, useRef } from 'react';
import { Appearance } from './Appearance';
import { sectionFor, sections } from './navigation';
import './navigation.css';

export * from '@rspress/core/theme-original';

function useRoute() {
  const lang: 'zh' | 'en' = useLang() === 'zh' ? 'zh' : 'en';
  const path = useLocation().pathname.replace(/^\/(zh\/)?/, '').replace(/(\.html|\/)$/, '');
  return { lang, path, zh: lang === 'zh', base: lang === 'zh' ? '/zh/' : '/', section: sectionFor(path) } as const;
}

function Sections() {
  const { base, section, lang, zh } = useRoute();
  return <nav className="mobile-sections" aria-label={zh ? '主导航' : 'Main'}>
    {sections.map(s => <Link key={s.en} href={base + s.groups[0].pages[0].path}
      aria-current={section === s ? 'true' : undefined}>{s[lang]}</Link>)}
  </nav>;
}

function Sidebar() {
  const { zh, section, base, path, lang } = useRoute();
  const ref = useRef<HTMLElement>(null);
  useEffect(() => {
    const el = ref.current;
    const selected = el?.querySelector('a[aria-current]');
    if (el && selected) {
      const delta = selected.getBoundingClientRect().top - el.getBoundingClientRect().top;
      if (delta > el.clientHeight - 60 || delta < 0) el.scrollTop += delta - el.clientHeight / 3;
    }
  }, [path]);
  if (!section) return null;
  return <nav className="mobile-side" ref={ref} aria-label={zh ? '章节目录' : 'In this section'}>
    {section.groups.map(g => <details key={g.en} open>
      <summary>{g[lang]}</summary>
      {g.pages.map(p => <Link href={base + p.path} key={p.path} aria-current={path === p.path ? 'page' : undefined}>
        {p[lang]}
      </Link>)}
    </details>)}
  </nav>;
}

export function Nav() {
  const { path, base, zh } = useRoute();
  const drawer = useRef<HTMLDialogElement>(null);
  const menu = zh ? '目录' : 'Navigation';
  useEffect(() => { drawer.current?.close(); }, [path, zh]);
  return <header className="mobile-header">
    <div className="mobile-bar">
      <button className="mobile-menu" type="button" aria-label={menu} onClick={() => drawer.current?.showModal()}>
        <svg width="20" height="20" viewBox="0 0 20 20" aria-hidden="true"><path d="M2 4h16M2 10h16M2 16h16" stroke="currentColor" strokeWidth="1.6"/></svg>
      </button>
      <Link className="mobile-logo" aria-label="IQuji Community Mobile" href={base}><img src="/favicon.svg" width="26" height="26" alt=""/>
        <span>IQuji Community</span> Mobile</Link>
      <Sections/>
      <div className="mobile-tools">
        <Search/>
        <Link href={(zh ? '/' : '/zh/') + (path === '404' ? '' : path)} aria-label={zh ? 'English' : '简体中文'}>{zh ? 'English' : '中文'}</Link>
        <a className="mobile-repo" href="https://github.com/haydardsx/iquji-community-mobile">GitHub</a>
        <Appearance zh={zh}/>
      </div>
    </div>
    <dialog ref={drawer} className="mobile-drawer" aria-label={menu}
      onClick={e => { if ((e.target as Element).closest('a')) drawer.current?.close(); }}>
      <form method="dialog"><strong>{menu}</strong><button>{zh ? '关闭' : 'Close'}</button></form>
      <Sections/><Sidebar/>
      <a href="https://github.com/haydardsx/iquji-community-mobile">GitHub</a>
    </dialog>
  </header>;
}

export function DocLayout({ components }: DocLayoutProps) {
  const { path } = useRoute();
  return <div className="mobile-docs">
    <Sidebar key={path}/>
    <main className="mobile-article" id="main-content">
      <div className="rp-doc rspress-doc"><DocContent components={components}/></div>
    </main>
  </div>;
}
