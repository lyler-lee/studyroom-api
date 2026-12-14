import { useCallback, useEffect, useRef, useState } from 'react';
import { api, getToken, setToken, setUnauthorizedHandler } from './api';
import { LogPanel } from './components/LogPanel';
import { describeBoardMessage } from './format';
import { LoginPage } from './pages/LoginPage';
import { NoticesPage } from './pages/NoticesPage';
import { ReservationsPage } from './pages/ReservationsPage';
import { RoomsPage } from './pages/RoomsPage';
import { StatsPage } from './pages/StatsPage';
import { connectBoard } from './socket';
import type { SocketState } from './socket';
import type { BoardMessage, User } from './types';

type Tab = 'rooms' | 'reservations' | 'notices' | 'stats';
type Toast = { id: number; text: string };

const TOAST_MS = 6000;

const SOCKET_TEXT: Record<SocketState, string> = {
  connecting: '실시간 연결 중',
  open: '실시간 연결됨',
  closed: '실시간 끊김 · 다시 연결 중'
};

export default function App() {
  const [user, setUser] = useState<User | null>(null);
  const [booting, setBooting] = useState(() => getToken() !== null);
  const [loginNotice, setLoginNotice] = useState<string | null>(null);
  const [tab, setTab] = useState<Tab>('rooms');
  const [socketState, setSocketState] = useState<SocketState>('connecting');
  const [occupancy, setOccupancy] = useState<Record<number, number>>({});
  const [boardEvent, setBoardEvent] = useState<BoardMessage | null>(null);
  const [toasts, setToasts] = useState<Toast[]>([]);
  const [logCollapsed, setLogCollapsed] = useState(false);
  const toastId = useRef(0);

  const logout = useCallback((notice: string | null) => {
    setToken(null);
    setUser(null);
    setTab('rooms');
    setOccupancy({});
    setBoardEvent(null);
    setToasts([]);
    setLoginNotice(notice);
  }, []);

  // 401 응답을 받으면 api.ts 가 이 함수를 불러 줍니다.
  useEffect(() => {
    setUnauthorizedHandler(() => logout('로그인이 풀렸습니다. 다시 로그인하세요.'));
  }, [logout]);

  // 새로 고침해도 로그인이 유지되게, 저장해 둔 토큰이 있으면 내 정보를 다시 물어봅니다.
  useEffect(() => {
    if (!getToken()) return;
    api
      .userInfo()
      .then(setUser)
      .catch((error) => {
        if (getToken()) setLoginNotice(`내 정보를 불러오지 못했습니다. ${error.message}`);
      })
      .finally(() => setBooting(false));
  }, []);

  // 로그인해 있는 동안 실시간 현황판에 연결해 둡니다. 로그아웃하면 끊습니다.
  useEffect(() => {
    if (!user) return;
    return connectBoard((message) => {
      if (message.type === 'OCCUPANCY') {
        // 재실 센서 값: 그 방 카드의 "지금 N명"만 바꿉니다.
        setOccupancy((prev) => ({ ...prev, [message.data.roomId]: message.data.count }));
        return;
      }
      // 예약 생성, 변경, 취소: 화면들이 다시 불러오도록 알리고, 구석에 알림을 잠깐 띄웁니다.
      setBoardEvent(message);
      const toast = { id: ++toastId.current, text: describeBoardMessage(message) };
      setToasts((prev) => [...prev, toast]);
      window.setTimeout(() => setToasts((prev) => prev.filter((t) => t.id !== toast.id)), TOAST_MS);
    }, setSocketState);
  }, [user]);

  const tabs: { id: Tab; label: string }[] = [
    { id: 'rooms', label: '스터디룸 찾기' },
    { id: 'reservations', label: user?.role === 'ADMIN' ? '전체 예약' : '내 예약' },
    { id: 'notices', label: '공지' }
  ];
  if (user?.role === 'ADMIN') tabs.push({ id: 'stats', label: '통계' });

  return (
    <div className={`shell ${logCollapsed ? 'log-collapsed' : ''}`}>
      <header className="topbar">
        <span className="brand">스터디룸 예약</span>
        {user && (
          <>
            <nav className="tabs" aria-label="화면 이동">
              {tabs.map((item) => (
                <button
                  key={item.id}
                  type="button"
                  className={`tab ${tab === item.id ? 'is-active' : ''}`}
                  aria-current={tab === item.id ? 'page' : undefined}
                  onClick={() => setTab(item.id)}
                >
                  {item.label}
                </button>
              ))}
            </nav>
            <div className="topbar-right">
              <span className={`socket socket-${socketState}`} role="status">
                <span className="socket-dot" aria-hidden="true" />
                {SOCKET_TEXT[socketState]}
              </span>
              <span className="who">
                {user.name}
                <span className="chip">{user.role === 'ADMIN' ? '관리자' : '사용자'}</span>
              </span>
              <button type="button" className="btn btn-small" onClick={() => logout(null)}>
                로그아웃
              </button>
            </div>
          </>
        )}
      </header>

      <div className="layout">
        <main className="main">
          {booting ? (
            <p className="muted">로그인 상태를 확인하는 중</p>
          ) : !user ? (
            <LoginPage
              notice={loginNotice}
              onLogin={(loggedIn) => {
                setLoginNotice(null);
                setUser(loggedIn);
              }}
            />
          ) : (
            <>
              {/* 스터디룸 찾기는 다른 탭에 다녀와도 고른 방과 검색 조건이 남도록, 지우지 않고 숨기기만 합니다. */}
              <div hidden={tab !== 'rooms'}>
                <RoomsPage occupancy={occupancy} boardEvent={boardEvent} />
              </div>
              {tab === 'reservations' && <ReservationsPage user={user} boardEvent={boardEvent} />}
              {tab === 'notices' && <NoticesPage />}
              {tab === 'stats' && <StatsPage />}
            </>
          )}
        </main>
        <LogPanel collapsed={logCollapsed} onToggle={() => setLogCollapsed((prev) => !prev)} />
      </div>

      <div className="toasts" aria-live="polite">
        {toasts.map((toast) => (
          <p key={toast.id} className="toast">
            {toast.text}
          </p>
        ))}
      </div>
    </div>
  );
}
