import type { ReactNode } from 'react';
import PhoneStage from './PhoneStage';

type MobileExampleProps = {
  id: string;
  language: 'en' | 'zh';
  title?: string;
  children: ReactNode;
};

/** 单个 UI 组件的独立 iPhone 17 手机视图实时预览卡，底部附带日间/夜间切换条与可折叠 Kotlin 源码。 */
export default function MobileExample({
  id,
  language,
  title,
  children,
}: MobileExampleProps) {
  const zh = language === 'zh';

  return (
    <div className="guide-example" data-example={id}>
      <PhoneStage componentId={id} language={language} title={title} showHeader eager />
      <details className="guide-example__source">
        <summary>
          <span>{'</>'}</span>
          <span>{zh ? '查看代码' : 'View code'}</span>
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
            <path d="m6 9 6 6 6-6" />
          </svg>
        </summary>
        {children}
      </details>
    </div>
  );
}
