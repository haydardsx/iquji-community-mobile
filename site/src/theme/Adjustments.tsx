import { useEffect, useState } from 'react';
import { presetDefaults, setPreferences, type Preferences } from './presets';

function kotlin(value: Preferences) {
  const lines = [
    'ThemeConfig(',
    '    darkTheme = ' + (value.mode === 'system' ? 'isSystemInDarkTheme()' : value.mode === 'dark') + ',',
    '    preset = IqujiThemePreset.fromId("' + value.preset + '"),',
    '    surfaceStyle = SurfaceStyle.' + value.material + ',',
    '    spacingPreset = SpacingPreset.' + value.density + ',',
  ];
  if (value.radius !== null) lines.push('    cornerRadius = ' + value.radius + '.dp,');
  if (value.shadow !== null) lines.push('    shadowIntensity = ' + value.shadow + ',');
  if (value.accent) lines.push('    accentColor = Color(0xFF' + value.accent.slice(1).toUpperCase() + '),');
  return [...lines, ')'].join('\n');
}

export function Adjustments({ zh, value }: { zh: boolean; value: Preferences }) {
  const palette = presetDefaults[value.preset];
  const radius = value.radius ?? palette.radius;
  const shadow = value.shadow ?? palette.shadow;
  const accent = value.accent ?? palette.action;
  const [copied, setCopied] = useState<'idle' | 'done' | 'manual'>('idle');
  useEffect(() => { setCopied('idle'); }, [value]);
  useEffect(() => {
    if (copied !== 'done') return;
    const timer = setTimeout(() => setCopied('idle'), 2200);
    return () => clearTimeout(timer);
  }, [copied]);
  async function copyConfig() {
    try {
      await navigator.clipboard.writeText(kotlin(value));
      setCopied('done');
    } catch { setCopied('manual'); }
  }
  const byStyle = zh ? '随风格' : 'Auto';
  return <div className="style-adjust">
    <div className="style-row">
      <span id="material-label">{zh ? '材质' : 'Material'}</span>
      <div className="style-modes" role="group" aria-labelledby="material-label">
        {(['Minimal', 'Solid', 'Frosted', 'Glass'] as const).map((material, i) =>
          <button key={material} type="button" data-material={material} aria-pressed={material === value.material}
            onClick={() => setPreferences({ material })}>
            {(zh ? [byStyle, '实色', '磨砂', '玻璃'] : [byStyle, 'Solid', 'Frosted', 'Glass'])[i]}
          </button>)}
      </div>
    </div>
    <div className="style-row">
      <span id="density-label">{zh ? '密度' : 'Density'}</span>
      <div className="style-modes" role="group" aria-labelledby="density-label">
        {(['Compact', 'Standard', 'Relaxed'] as const).map((density, i) =>
          <button key={density} type="button" data-density={density} aria-pressed={density === value.density}
            onClick={() => setPreferences({ density })}>
            {(zh ? ['紧凑', '标准', '宽松'] : ['Compact', 'Standard', 'Relaxed'])[i]}
          </button>)}
      </div>
    </div>
    <div className="style-row">
      <label htmlFor="mobile-radius">{zh ? '圆角' : 'Radius'}</label>
      <div className="style-value">
        <input id="mobile-radius" type="range" min="0" max="24" step="1" value={radius}
          aria-valuetext={radius + ' dp'} onChange={e => setPreferences({ radius: e.currentTarget.valueAsNumber })}/>
        <output htmlFor="mobile-radius">{radius} dp</output>
        <button type="button" aria-label={zh ? '圆角随风格' : 'Use preset radius'} aria-pressed={value.radius === null}
          onClick={() => setPreferences({ radius: null })}>{byStyle}</button>
      </div>
    </div>
    <div className="style-row">
      <label htmlFor="mobile-shadow">{zh ? '阴影' : 'Shadow'}</label>
      <div className="style-value">
        <input id="mobile-shadow" type="range" min="0" max="10" step="1" value={shadow}
          aria-valuetext={shadow === 0 ? (zh ? '关闭' : 'Off') : shadow + ' / 10'}
          onChange={e => setPreferences({ shadow: e.currentTarget.valueAsNumber })}/>
        <output htmlFor="mobile-shadow">{shadow === 0 ? (zh ? '关闭' : 'Off') : shadow + '/10'}</output>
        <button type="button" aria-label={zh ? '阴影随风格' : 'Use preset shadow'} aria-pressed={value.shadow === null}
          onClick={() => setPreferences({ shadow: null })}>{byStyle}</button>
      </div>
    </div>
    <div className="style-row">
      <label htmlFor="mobile-accent">{zh ? '主色' : 'Accent'}</label>
      <div className="style-value">
        <label className="style-color">
          <input id="mobile-accent" type="color" value={accent} aria-label={zh ? '选择主色' : 'Choose accent'}
            onChange={e => setPreferences({ accent: e.currentTarget.value })}/>
          {accent.toUpperCase()}
        </label>
        <button type="button" aria-label={zh ? '主色随风格' : 'Use preset accent'} aria-pressed={value.accent === null}
          onClick={() => setPreferences({ accent: null })}>{byStyle}</button>
      </div>
    </div>
    <div className="style-export">
      <span>{zh ? '适用于所有组件与页面示例' : 'Applies to all previews'}</span>
      <button type="button" onClick={copyConfig} aria-live="polite">
        {copied === 'done' ? (zh ? '已复制' : 'Copied') : (zh ? '复制 Kotlin 配置' : 'Copy Kotlin config')}
      </button>
    </div>
    {copied === 'manual' && <textarea readOnly aria-label="ThemeConfig" rows={6}
      value={kotlin(value)} onFocus={e => e.currentTarget.select()}/>}
  </div>;
}
