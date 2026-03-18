import type { Router } from 'vue-router';
import { subscribeSiteEvent, type SiteEventDetail } from '@/utils/siteEvents';

const TELEMETRY_KEY = 'xiaoshen-telemetry';
const MAX_TELEMETRY_ENTRIES = 60;

interface TelemetryEntry {
  type: string;
  path?: string;
  routeName?: string;
  from?: string;
  value?: number;
  unit?: string;
  level?: 'info' | 'error';
  message?: string;
  source?: string;
  timestamp: string;
  payload?: Record<string, unknown>;
}

function readEntries() {
  if (typeof window === 'undefined') {
    return [];
  }

  try {
    return JSON.parse(localStorage.getItem(TELEMETRY_KEY) || '[]') as TelemetryEntry[];
  } catch {
    localStorage.removeItem(TELEMETRY_KEY);
    return [];
  }
}

function persistEntry(entry: TelemetryEntry) {
  if (typeof window === 'undefined') {
    return;
  }

  const nextEntries = [entry, ...readEntries()].slice(0, MAX_TELEMETRY_ENTRIES);
  localStorage.setItem(TELEMETRY_KEY, JSON.stringify(nextEntries));
}

export function trackTelemetry(entry: Omit<TelemetryEntry, 'timestamp'>) {
  const payload = {
    ...entry,
    timestamp: new Date().toISOString(),
  } satisfies TelemetryEntry;

  persistEntry(payload);

  if (import.meta.env.DEV) {
    console.info('[xiaoshen-telemetry]', payload);
  }
}

function observePerformanceMetric(
  type: 'largest-contentful-paint' | 'paint' | 'layout-shift',
  handler: (entry: PerformanceEntry) => void,
) {
  if (typeof window === 'undefined' || typeof PerformanceObserver === 'undefined') {
    return;
  }

  try {
    const observer = new PerformanceObserver((list) => {
      list.getEntries().forEach(handler);
    });
    observer.observe({ type, buffered: true });
  } catch {
    // Ignore unsupported metrics in older browsers.
  }
}

function installPerformanceTracking() {
  observePerformanceMetric('paint', (entry) => {
    if (entry.name !== 'first-contentful-paint') {
      return;
    }

    trackTelemetry({
      type: 'web_vital',
      level: 'info',
      value: entry.startTime,
      unit: 'ms',
      payload: { metric: 'FCP' },
    });
  });

  observePerformanceMetric('largest-contentful-paint', (entry) => {
    trackTelemetry({
      type: 'web_vital',
      level: 'info',
      value: entry.startTime,
      unit: 'ms',
      payload: { metric: 'LCP' },
    });
  });

  observePerformanceMetric('layout-shift', (entry) => {
    const layoutShiftEntry = entry as PerformanceEntry & {
      value?: number;
      hadRecentInput?: boolean;
    };
    if (layoutShiftEntry.hadRecentInput) {
      return;
    }

    trackTelemetry({
      type: 'web_vital',
      level: 'info',
      value: layoutShiftEntry.value ?? 0,
      unit: 'score',
      payload: { metric: 'CLS' },
    });
  });
}

function installErrorTracking() {
  if (typeof window === 'undefined') {
    return;
  }

  window.addEventListener('error', (event) => {
    trackTelemetry({
      type: 'runtime_error',
      level: 'error',
      message: event.message,
      source: event.filename,
      payload: {
        line: event.lineno,
        column: event.colno,
      },
    });
  });

  window.addEventListener('unhandledrejection', (event) => {
    trackTelemetry({
      type: 'promise_rejection',
      level: 'error',
      message:
        typeof event.reason === 'string'
          ? event.reason
          : event.reason?.message || 'Unhandled promise rejection',
    });
  });
}

function installBusinessEventTracking() {
  return subscribeSiteEvent((event: SiteEventDetail) => {
    trackTelemetry({
      type: 'business_event',
      level: 'info',
      payload: {
        eventType: event.type,
        action: event.action,
        actorId: event.actorId,
        contentId: event.content?.id,
        contentTitle: event.content?.title,
      },
    });
  });
}

export function initTelemetry(router: Router) {
  installErrorTracking();
  installPerformanceTracking();

  router.afterEach((to, from) => {
    trackTelemetry({
      type: 'page_view',
      level: 'info',
      path: to.fullPath,
      routeName: String(to.name || ''),
      from: from.fullPath,
    });
  });

  return installBusinessEventTracking();
}
