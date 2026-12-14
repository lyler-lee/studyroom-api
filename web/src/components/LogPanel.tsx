import { useState, useSyncExternalStore } from 'react';
import { API_BASE_URL } from '../api';
import { prettyJson } from '../format';
import { clearLogs, getLogs, subscribeLogs } from '../log';
import type { LogEntry } from '../types';

type Props = { collapsed: boolean; onToggle: () => void };

// 통신 기록 패널. 화면이 보낸 HTTP 요청과 서버가 보낸 WebSocket 메시지를 최신순으로 보여 줍니다.
export function LogPanel({ collapsed, onToggle }: Props) {
  const logs = useSyncExternalStore(subscribeLogs, getLogs);
  const [openId, setOpenId] = useState<number | null>(null);

  return (
    <aside className="log-panel" aria-label="통신 기록">
      <div className="log-head">
        <h2>통신 기록</h2>
        <span className="log-count">{logs.length}줄</span>
        <button type="button" className="btn btn-small" onClick={clearLogs} disabled={logs.length === 0}>
          지우기
        </button>
        <button type="button" className="btn btn-small log-toggle" onClick={onToggle} aria-expanded={!collapsed}>
          {collapsed ? '펼치기' : '접기'}
        </button>
      </div>

      <div className="log-body">
        <dl className="log-legend">
          <div>
            <dt className="tag tag-http">HTTP</dt>
            <dd>화면이 요청하고 서버가 답합니다.</dd>
          </div>
          <div>
            <dt className="tag tag-ws">WS</dt>
            <dd>연결해 둔 WebSocket 으로 서버가 먼저 보냅니다.</dd>
          </div>
        </dl>

        {logs.length === 0 ? (
          <p className="log-empty">아직 기록이 없습니다. 화면을 눌러 보면 여기에 한 줄씩 쌓입니다.</p>
        ) : (
          <ol className="log-list">
            {logs.map((log) => (
              <LogRow
                key={log.id}
                log={log}
                open={openId === log.id}
                onToggle={() => setOpenId(openId === log.id ? null : log.id)}
              />
            ))}
          </ol>
        )}
      </div>
    </aside>
  );
}

function statusClass(status: number): string {
  return status >= 200 && status < 300 ? 'status-ok' : 'status-fail';
}

function LogRow({ log, open, onToggle }: { log: LogEntry; open: boolean; onToggle: () => void }) {
  return (
    <li className={`log-row log-${log.kind.toLowerCase()}`}>
      <button type="button" className="log-line" onClick={onToggle} aria-expanded={open}>
        {log.kind === 'HTTP' ? (
          <>
            <span className="log-top">
              <span className="tag tag-http">HTTP</span>
              <span className="log-method">{log.method}</span>
              <span className={`log-status ${statusClass(log.status)}`}>{log.status === 0 ? '응답 없음' : log.status}</span>
              <span className="log-ms">{log.ms}ms</span>
              <span className="log-time">{log.time}</span>
            </span>
            <span className="log-sub">{log.path}</span>
          </>
        ) : (
          <>
            <span className="log-top">
              <span className="tag tag-ws">WS</span>
              <span className="log-method">{log.type}</span>
              <span className="log-time">{log.time}</span>
            </span>
            <span className="log-sub">{log.summary}</span>
          </>
        )}
      </button>

      {open && log.kind === 'HTTP' && (
        <div className="log-detail">
          <h3>주소</h3>
          <pre>{`${log.method} ${API_BASE_URL}${log.path}`}</pre>
          <h3>요청 본문</h3>
          <pre>{log.requestBody === undefined ? '없음' : prettyJson(log.requestBody)}</pre>
          <h3>응답 본문</h3>
          <pre>{log.responseBody == null ? '없음' : prettyJson(log.responseBody)}</pre>
        </div>
      )}
      {open && log.kind === 'WS' && (
        <div className="log-detail">
          <h3>받은 메시지</h3>
          <pre>{log.body === undefined ? '없음 (연결 상태가 바뀐 기록입니다)' : prettyJson(log.body)}</pre>
        </div>
      )}
    </li>
  );
}
