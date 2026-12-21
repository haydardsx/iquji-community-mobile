import { useCallback, useEffect, useRef, useState } from 'react';
import { useDark } from '@rspress/core/runtime';
import { setPreferences, usePreferences } from './theme/presets';
import { usePreviewSlot } from './PhonePreviewPool';

type PhoneStageProps = {
  componentId: string;
  language: 'en' | 'zh';
  title?: string;
  showHeader?: boolean;
  eager?: boolean;
};

/** 标准 iPhone 17 (402×874) 交互手机视图外壳，并在手机底部集成日间模式 / 夜间模式切换条。 */
export default function PhoneStage({
  componentId,
  language,
  title,
  showHeader = false,
  eager = true,
}: PhoneStageProps) {
  const zh = language === 'zh';
  const [element, setElement] = useState<HTMLDivElement | null>(null);
  const iframeRef = useRef<HTMLIFrameElement>(null);
  const pool = usePreviewSlot(componentId, eager ? null : element);
  const active = eager || pool.active;
  const dark = useDark();
  const preferences = usePreferences();
  const [reloadNonce, setReloadNonce] = useState(0);
  const themeParam = dark ? 'dark' : 'light';
  const frameSrc = `/showcase/index.html?lang=${language}&component=${encodeURIComponent(componentId)}&r=${reloadNonce}`;
  const pushThemeToFrame = useCallback(() => {
    iframeRef.current?.contentWindow?.postMessage({ type: 'iquji-theme', dark, ...preferences }, location.origin);
  }, [dark, preferences]);

  useEffect(() => {
    const receive = (event: MessageEvent) => {
      if (!event.source || event.source !== iframeRef.current?.contentWindow || event.origin !== location.origin) return;
      if (event.data?.type === 'iquji-ready') pushThemeToFrame();
      if (event.data?.type === 'iquji-mode' && typeof event.data.dark === 'boolean') {
        setPreferences({ mode: event.data.dark ? 'dark' : 'light' });
      }
    };
    window.addEventListener('message', receive);
    pushThemeToFrame();
    return () => window.removeEventListener('message', receive);
  }, [pushThemeToFrame, active, reloadNonce]);

  return (
    <div className="phone-stage" ref={setElement}>
      {showHeader && (
        <div className="phone-stage__bar">
          <div className="phone-stage__meta">
            <span className="phone-stage__badge">iPhone 17 · 402×874</span>
            {title && <span>{title}</span>}
          </div>
          <div className="phone-stage__controls">
            <button
              type="button"
              className="phone-stage__btn"
              onClick={() => {
                setReloadNonce((n) => n + 1);
                if (!eager) pool.activate();
              }}
            >
              {zh ? '重置' : 'Reset'}
            </button>
          </div>
        </div>
      )}

      <div className={showHeader ? 'phone-stage__viewport' : 'phone-stage__hero-wrap'}>
        <div
          className="phone-bezel"
          aria-label={title ?? (zh ? 'iPhone 17 交互手机视图' : 'iPhone 17 interactive preview')}
        >
          <div className="phone-bezel__screen" data-preview-theme={themeParam}>
            <div className="phone-bezel__statusbar" aria-hidden="true">
              <span className="phone-bezel__time">9:41</span>
              <span className="phone-bezel__island" />
              <span className="phone-bezel__signals">
                <svg width="16" height="11" viewBox="0 0 16 11" fill="currentColor">
                  <rect x="0" y="7" width="2.6" height="4" rx="0.8" />
                  <rect x="4.2" y="5" width="2.6" height="6" rx="0.8" />
                  <rect x="8.4" y="2.8" width="2.6" height="8.2" rx="0.8" />
                  <rect x="12.6" y="0.5" width="2.6" height="10.5" rx="0.8" />
                </svg>
                <svg width="22" height="11" viewBox="0 0 22 11" fill="none">
                  <rect x="0.7" y="1" width="18" height="9" rx="2.6" stroke="currentColor" strokeOpacity="0.45" strokeWidth="1.1" />
                  <rect x="2.2" y="2.5" width="14" height="6" rx="1.5" fill="currentColor" />
                  <path d="M20 3.7v3.6c.7-.3 1.2-.95 1.2-1.8s-.5-1.5-1.2-1.8z" fill="currentColor" fillOpacity="0.45" />
                </svg>
              </span>
            </div>

            {active ? (
              <iframe
                ref={iframeRef}
                key={`${componentId}-${reloadNonce}`}
                className="phone-bezel__frame"
                title={title ?? componentId}
                src={frameSrc}
                onLoad={pushThemeToFrame}
              />
            ) : (
              <div className="phone-bezel__placeholder">
                <p>
                  {zh
                    ? '滚动至此区域将自动加载 Compose 手机实时预览'
                    : 'Scroll into view or tap to launch live Compose mobile preview'}
                </p>
                <button
                  type="button"
                  className="phone-stage__btn"
                  onClick={pool.activate}
                >
                  {zh ? '启动手机预览' : 'Launch mobile preview'}
                </button>
              </div>
            )}

            <div className="phone-bezel__homebar" aria-hidden="true">
              <span />
            </div>
          </div>
        </div>

        <div
          className="phone-mode-bar"
          role="group"
          aria-label={zh ? '手机外观切换' : 'Phone appearance mode'}
        >
          <button
            type="button"
            className="phone-mode-bar__btn"
            aria-pressed={!dark}
            onClick={() => {
              setPreferences({ mode: 'light' });
              if (!eager) pool.activate();
            }}
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              <circle cx="12" cy="12" r="4" />
              <path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41" />
            </svg>
            <span>{zh ? '日间模式' : 'Day Mode'}</span>
          </button>
          <button
            type="button"
            className="phone-mode-bar__btn"
            aria-pressed={dark}
            onClick={() => {
              setPreferences({ mode: 'dark' });
              if (!eager) pool.activate();
            }}
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              <path d="M20.985 12.486a9 9 0 1 1-9.473-9.472c.405-.022.617.46.402.803a6 6 0 0 0 8.268 8.268c.344-.215.825-.004.803.401" />
            </svg>
            <span>{zh ? '夜间模式' : 'Night Mode'}</span>
          </button>
        </div>
      </div>
    </div>
  );
}
