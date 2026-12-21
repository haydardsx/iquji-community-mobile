import { useDark } from '@rspress/core/runtime';
import { Adjustments } from './Adjustments';
import { defaults, presets, presetStyles, setPreferences, useSiteTheme } from './presets';

export function Appearance({ zh }: { zh: boolean }) {
  const value = useSiteTheme();
  const dark = useDark();
  const modeLabel = dark ? (zh ? '浅色主题' : 'Light theme') : (zh ? '深色主题' : 'Dark theme');
  const modeOptions = zh ? '明暗模式' : 'Color mode';
  const title = zh ? '外观' : 'Appearance';
  return <>
    <style>{presetStyles}</style>
    <div className="mode-tools" role="group" aria-label={modeOptions}>
      <button type="button" className="mode-toggle" aria-label={modeLabel} title={modeLabel}
        onClick={() => setPreferences({ mode: dark ? 'light' : 'dark' })}>
        <svg width="18" height="18" viewBox="0 0 24 24" stroke="currentColor" fill="none" strokeWidth="1.8"
          strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          {dark ? <><circle cx="12" cy="12" r="4"/><path d="M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.4 1.4m11.2 11.2L19 19M5 19l1.4-1.4M17.6 6.4 19 5"/></>
            : <path d="M21 13.1A9.1 9.1 0 0 1 10.9 3 9.1 9.1 0 1 0 21 13.1Z"/>}
        </svg>
      </button>
      <button type="button" className="mode-options" popoverTarget="mobile-modes" title={modeOptions} aria-label={modeOptions}>
        <svg width="12" height="12" viewBox="0 0 12 12" fill="none" stroke="currentColor" strokeWidth="1.5" aria-hidden="true"><path d="m2 4 4 4 4-4"/></svg>
      </button>
      <div id="mobile-modes" popover="auto">
        {(['system', 'light', 'dark'] as const).map((mode, i) =>
          <button type="button" key={mode} data-mode={mode} aria-pressed={value.mode === mode}
            popoverTarget="mobile-modes" popoverTargetAction="hide" onClick={() => setPreferences({ mode })}>
            {(zh ? ['跟随系统', '浅色', '深色'] : ['System', 'Light', 'Dark'])[i]}
            {value.mode === mode && <svg width="14" height="14" viewBox="0 0 14 14" fill="none" stroke="currentColor"
              strokeWidth="1.6" aria-hidden="true"><path d="m2 7 3 3 7-7"/></svg>}
          </button>)}
      </div>
    </div>
    <button type="button" popoverTarget="mobile-appearance" className="style-toggle" aria-label={title} title={title}>
      <svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" aria-hidden="true">
        <path d="M3 7h4m4 0h10M3 17h10m4 0h4" strokeLinecap="round"/>
        <circle cx="9" cy="7" r="2.5"/><circle cx="15" cy="17" r="2.5"/>
      </svg><span>{title}</span>
    </button>
    <section popover="auto" id="mobile-appearance" aria-label={title}>
      <div className="style-head">
        <strong>{title}</strong>
        <button type="button" onClick={() => setPreferences({ ...defaults, mode: value.mode })}>{zh ? '恢复默认' : 'Reset'}</button>
        <button type="button" aria-label={zh ? '关闭' : 'Close'} popoverTarget="mobile-appearance" popoverTargetAction="hide">
          <svg width="16" height="16" viewBox="0 0 16 16" aria-hidden="true"><path stroke="currentColor" strokeWidth="1.6" d="m3 3 10 10M13 3 3 13" /></svg>
        </button>
      </div>
      <Adjustments zh={zh} value={value}/>
      <div className="style-samples" role="group" aria-label={zh ? '主题风格' : 'Style'}>
        {presets.map(p => <button key={p.id} type="button" data-preset-id={p.id}
          aria-pressed={value.preset === p.id} onClick={() => setPreferences({ preset: p.id })}>
          <span className="sample" aria-hidden="true" data-style={p.id}><span><i/><b/></span></span>
          {zh ? p.zh : p.en}
        </button>)}
      </div>
    </section>
  </>;
}
