import { defaults, presets, presetStyles, setPreferences, useSiteTheme } from './presets';

export function Appearance({ zh }: { zh: boolean }) {
  const value = useSiteTheme();
  const title = zh ? '外观' : 'Appearance';
  return <>
    <style>{presetStyles}</style>
    <button type="button" popoverTarget="mobile-appearance" className="style-toggle" aria-label={title} title={title}>
      <svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" aria-hidden="true">
        <rect x="3" y="3" width="18" height="18" rx="6" />
        <path d="M12 3v18" /><path d="M12 4h3a5 5 0 0 1 5 5v6a5 5 0 0 1-5 5h-3Z" fill="currentColor" />
      </svg><span>{title}</span>
    </button>
    <section popover="auto" id="mobile-appearance" aria-label={title}>
      <div className="style-head">
        <strong>{title}</strong>
        <button type="button" onClick={() => setPreferences(defaults)}>{zh ? '恢复默认' : 'Reset'}</button>
        <button type="button" aria-label={zh ? '关闭' : 'Close'} popoverTarget="mobile-appearance" popoverTargetAction="hide">
          <svg width="16" height="16" viewBox="0 0 16 16" aria-hidden="true"><path stroke="currentColor" strokeWidth="1.6" d="m3 3 10 10M13 3 3 13" /></svg>
        </button>
      </div>
      <div className="style-modes" role="group" aria-label={zh ? '明暗模式' : 'Color mode'}>
        {(['system', 'light', 'dark'] as const).map((mode, i) =>
          <button key={mode} type="button" data-mode={mode} aria-pressed={mode === value.mode}
            onClick={() => setPreferences({ mode })}>
            {(zh ? ['跟随系统', '浅色', '深色'] : ['System', 'Light', 'Dark'])[i]}
          </button>)}
      </div>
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
