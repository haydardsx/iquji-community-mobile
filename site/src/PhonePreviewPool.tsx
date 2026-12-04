import { useEffect, useState } from 'react';

const MAX_ACTIVE_PREVIEWS = 4;

type Listener = () => void;

const activeOrder: string[] = [];
const visibleSet = new Set<string>();
const listeners = new Set<Listener>();

function notify() {
  for (const listener of listeners) listener();
}

function touchActive(id: string) {
  const existing = activeOrder.indexOf(id);
  if (existing !== -1) {
    activeOrder.splice(existing, 1);
    activeOrder.push(id);
    return;
  }
  while (activeOrder.length >= MAX_ACTIVE_PREVIEWS) {
    const evictIdx = activeOrder.findIndex((candidate) => !visibleSet.has(candidate));
    const removeAt = evictIdx >= 0 ? evictIdx : 0;
    activeOrder.splice(removeAt, 1);
  }
  activeOrder.push(id);
}

/** 协调页面内多个 Compose Wasm 手机预览实例，控制并发 WebGL 上下文不超过上限。 */
export function usePreviewSlot(id: string, element: HTMLElement | null): {
  active: boolean;
  activate: () => void;
} {
  const [, setTick] = useState(0);

  useEffect(() => {
    const listener = () => setTick((n) => n + 1);
    listeners.add(listener);
    return () => {
      listeners.delete(listener);
      visibleSet.delete(id);
      const idx = activeOrder.indexOf(id);
      if (idx !== -1) {
        activeOrder.splice(idx, 1);
        notify();
      }
    };
  }, [id]);

  useEffect(() => {
    if (!element || typeof IntersectionObserver === 'undefined') return;
    const observer = new IntersectionObserver(
      (entries) => {
        for (const entry of entries) {
          if (entry.isIntersecting) {
            visibleSet.add(id);
            touchActive(id);
            notify();
          } else {
            visibleSet.delete(id);
          }
        }
      },
      { rootMargin: '120px 0px' },
    );
    observer.observe(element);
    return () => observer.disconnect();
  }, [id, element]);

  const active = activeOrder.includes(id);
  const activate = () => {
    visibleSet.add(id);
    touchActive(id);
    notify();
  };

  return { active, activate };
}
