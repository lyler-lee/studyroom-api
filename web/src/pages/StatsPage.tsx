import { useState } from 'react';
import type { FormEvent } from 'react';
import { api } from '../api';
import { ErrorBox } from '../components/ErrorBox';
import { useLoad } from '../useLoad';

// 통계 (ADMIN 전용). 기간 안에 시작한 예약을 서버가 세어서 줍니다.
export function StatsPage() {
  const [from, setFrom] = useState('2026-12-01');
  const [to, setTo] = useState('2026-12-03');
  const [period, setPeriod] = useState({ from: '2026-12-01', to: '2026-12-03' });

  const rooms = useLoad(() => api.roomStats(period.from, period.to), [period]);
  const hours = useLoad(() => api.hourStats(period.from, period.to), [period]);

  function submit(event: FormEvent) {
    event.preventDefault();
    setPeriod({ from, to });
  }

  // 막대 길이는 가장 큰 값을 100%로 놓고 비율로 정합니다.
  const maxHours = Math.max(1, ...(rooms.data ?? []).map((row) => row.totalHours));
  const hourRows = [...(hours.data ?? [])].sort((a, b) => a.hour - b.hour);
  const maxCount = Math.max(1, ...hourRows.map((row) => row.count));

  return (
    <div className="page">
      <h1>통계</h1>

      <form className="panel filter-row" onSubmit={submit}>
        <div className="field">
          <label htmlFor="stats-from">시작일</label>
          <input id="stats-from" type="date" value={from} onChange={(e) => setFrom(e.target.value)} />
        </div>
        <div className="field">
          <label htmlFor="stats-to">종료일</label>
          <input id="stats-to" type="date" value={to} onChange={(e) => setTo(e.target.value)} />
        </div>
        <button type="submit" className="btn btn-primary">
          조회
        </button>
        {(rooms.loading || hours.loading) && <span className="muted">불러오는 중</span>}
      </form>

      <section className="panel">
        <h2>방별 이용 통계</h2>
        <ErrorBox error={rooms.error} />
        {rooms.data && rooms.data.length === 0 && <p className="empty">이 기간에는 예약이 없습니다.</p>}
        {rooms.data && rooms.data.length > 0 && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>스터디룸</th>
                  <th className="num">예약</th>
                  <th className="num">취소</th>
                  <th className="num">이용 시간</th>
                  <th className="bar-col">이용 시간 비교</th>
                </tr>
              </thead>
              <tbody>
                {rooms.data.map((row) => (
                  <tr key={row.roomId}>
                    <td>{row.roomName}</td>
                    <td className="num">{row.reservedCount}건</td>
                    <td className="num">{row.canceledCount}건</td>
                    <td className="num">{row.totalHours}시간</td>
                    <td className="bar-col">
                      <span className="bar" style={{ width: `${(row.totalHours / maxHours) * 100}%` }} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <section className="panel">
        <h2>시작 시각별 예약 건수</h2>
        <ErrorBox error={hours.error} />
        {hours.data && hourRows.length === 0 && <p className="empty">이 기간에는 예약이 없습니다.</p>}
        {hourRows.length > 0 && (
          <ul className="hour-bars">
            {hourRows.map((row) => (
              <li key={row.hour}>
                <span className="hour-label">{row.hour}시</span>
                <span className="bar" style={{ width: `${(row.count / maxCount) * 100}%` }} />
                <span className="hour-count">{row.count}건</span>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  );
}
