import { useState } from 'react';
import type { FormEvent } from 'react';
import { API_BASE_URL, api, setToken } from '../api';
import type { ApiError } from '../api';
import { ErrorBox } from '../components/ErrorBox';
import type { User } from '../types';
import { toApiError } from '../useLoad';

// 수업용 기본 계정. 버튼을 누르면 이메일과 비밀번호를 채워 줍니다.
const ACCOUNTS = [
  { label: '김민지', email: 'kim@studyroom.kr', password: 'user1234' },
  { label: '이서준', email: 'lee@studyroom.kr', password: 'user1234' },
  { label: '박하윤', email: 'park@studyroom.kr', password: 'user1234' },
  { label: '관리자', email: 'admin@studyroom.kr', password: 'admin1234' }
];

type Props = { notice: string | null; onLogin: (user: User) => void };

export function LoginPage({ notice, onLogin }: Props) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<ApiError | null>(null);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      // 1) 로그인해서 토큰을 받고  2) 그 토큰으로 내 정보를 물어봅니다. 통신 기록에 두 줄이 남습니다.
      const result = await api.login(email, password);
      setToken(result.accessToken);
      onLogin(await api.userInfo());
    } catch (e) {
      setToken(null);
      setError(toApiError(e));
      setBusy(false);
    }
  }

  return (
    <section className="login">
      <h1>로그인</h1>
      <p className="muted">로그인하면 서버가 토큰을 줍니다. 그다음 요청부터는 화면이 이 토큰을 헤더에 붙여 보냅니다.</p>

      {notice && <p className="notice-line">{notice}</p>}

      <form className="panel form-stack" onSubmit={submit}>
        <div className="field">
          <label htmlFor="login-email">이메일</label>
          <input id="login-email" type="text" autoComplete="username" value={email} onChange={(e) => setEmail(e.target.value)} />
        </div>
        <div className="field">
          <label htmlFor="login-password">비밀번호</label>
          <input
            id="login-password"
            type="password"
            autoComplete="current-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
        </div>
        <button type="submit" className="btn btn-primary" disabled={busy}>
          {busy ? '로그인하는 중' : '로그인'}
        </button>
        <ErrorBox error={error} />
      </form>

      <div className="panel">
        <h2>기본 계정으로 채우기</h2>
        <div className="button-row">
          {ACCOUNTS.map((account) => (
            <button
              key={account.email}
              type="button"
              className="btn"
              onClick={() => {
                setEmail(account.email);
                setPassword(account.password);
              }}
            >
              {account.label}
            </button>
          ))}
        </div>
        <p className="muted small">두 창에 서로 다른 계정으로 로그인하면, 한쪽에서 한 예약이 다른 쪽 화면에 바로 나타납니다.</p>
      </div>

      <p className="muted small">API 서버 주소: {API_BASE_URL}</p>
    </section>
  );
}
