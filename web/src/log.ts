import type { LogEntry, NewLog } from './types';

// 통신 기록 저장소. api.ts 와 socket.ts 가 addLog 로 한 줄씩 넣고, 통신 기록 패널이 읽어서 그립니다.
const MAX_LOGS = 100;

let logs: LogEntry[] = [];
let nextId = 1;
const listeners = new Set<() => void>();

function notify() {
  listeners.forEach((listener) => listener());
}

function nowText(): string {
  const now = new Date();
  return [now.getHours(), now.getMinutes(), now.getSeconds()].map((n) => String(n).padStart(2, '0')).join(':');
}

// 새 줄을 맨 위에 넣고, 100줄이 넘으면 오래된 줄부터 버립니다.
export function addLog(entry: NewLog) {
  logs = [{ ...entry, id: nextId++, time: nowText() }, ...logs].slice(0, MAX_LOGS);
  notify();
}

export function clearLogs() {
  logs = [];
  notify();
}

// 아래 두 함수는 React 의 useSyncExternalStore 에 넘겨 씁니다.
export function subscribeLogs(listener: () => void) {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

export function getLogs() {
  return logs;
}
