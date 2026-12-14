import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { api } from '../api';
import type { ApiError } from '../api';
import { ErrorBox } from '../components/ErrorBox';
import { Pager } from '../components/Pager';
import { dateOf, timeOf, toRequestDateTime } from '../format';
import type { BoardMessage, Reservation, ReservationFilter, ReservationStatus, User } from '../types';
import { toApiError, useLoad } from '../useLoad';

const LIMIT = 5;

type Props = { user: User; boardEvent: BoardMessage | null };

// 내 예약 (ADMIN 은 전체 예약). 누구 예약까지 보여 줄지는 서버가 토큰을 보고 정합니다.
export function ReservationsPage({ user, boardEvent }: Props) {
  const isAdmin = user.role === 'ADMIN';
  const [status, setStatus] = useState<ReservationStatus | ''>('');
  const [order, setOrder] = useState<'asc' | 'desc'>('asc');
  const [page, setPage] = useState(0);
  const [reloadCount, setReloadCount] = useState(0);
  const [editing, setEditing] = useState<Reservation | null>(null);
  const [confirmId, setConfirmId] = useState<number | null>(null);
  const [error, setError] = useState<ApiError | null>(null);
  const [done, setDone] = useState<string | null>(null);

  // 실시간 반영: 예약 메시지가 오면 목록을 다시 불러옵니다.
  useEffect(() => {
    if (boardEvent) setReloadCount((n) => n + 1);
  }, [boardEvent]);

  const list = useLoad(() => {
    const filter: ReservationFilter = {};
    if (status) filter.status = status;
    return api.reservations(filter, { key: 'startAt', value: order }, page, LIMIT);
  }, [status, order, page, reloadCount], 150);

  async function cancel(reservationId: number) {
    setError(null);
    setDone(null);
    try {
      await api.cancelReservation(reservationId);
      setDone(`${reservationId}번 예약을 취소했습니다.`);
    } catch (e) {
      setError(toApiError(e));
    }
    setConfirmId(null);
    setReloadCount((n) => n + 1);
  }

  return (
    <div className="page">
      <h1>{isAdmin ? '전체 예약' : '내 예약'}</h1>

      <div className="panel">
        <div className="filter-row">
          <div className="field">
            <label htmlFor="resv-status">상태</label>
            <select
              id="resv-status"
              value={status}
              onChange={(e) => {
                setStatus(e.target.value as ReservationStatus | '');
                setPage(0);
              }}
            >
              <option value="">전체</option>
              <option value="RESERVED">예약됨</option>
              <option value="CANCELED">취소됨</option>
            </select>
          </div>
          <div className="field">
            <label htmlFor="resv-order">정렬</label>
            <select id="resv-order" value={order} onChange={(e) => setOrder(e.target.value as 'asc' | 'desc')}>
              <option value="asc">시작 시각 빠른 순</option>
              <option value="desc">시작 시각 늦은 순</option>
            </select>
          </div>
          {list.loading && <span className="muted">불러오는 중</span>}
        </div>

        {done && (
          <p className="done-line" role="status">
            {done}
          </p>
        )}
        <ErrorBox error={error} />
        <ErrorBox error={list.error} />

        {list.data && list.data.result.length === 0 && (
          <p className="empty">예약이 없습니다. 스터디룸 찾기에서 방을 골라 예약해 보세요.</p>
        )}

        {list.data && list.data.result.length > 0 && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>번호</th>
                  <th>스터디룸</th>
                  {isAdmin && <th>예약자</th>}
                  <th>날짜</th>
                  <th>시간</th>
                  <th className="num">인원</th>
                  <th>목적</th>
                  <th>상태</th>
                  <th>관리</th>
                </tr>
              </thead>
              <tbody>
                {list.data.result.map((r) => (
                  <tr key={r.reservationId} className={r.status === 'CANCELED' ? 'row-canceled' : ''}>
                    <td>{r.reservationId}</td>
                    <td>{r.roomName}</td>
                    {isAdmin && <td>{r.reserverName}</td>}
                    <td className="nowrap">{dateOf(r.startAt)}</td>
                    <td className="nowrap">
                      {timeOf(r.startAt)}~{timeOf(r.endAt)}
                    </td>
                    <td className="num">{r.headCount}명</td>
                    <td>{r.purpose}</td>
                    <td className="nowrap">{r.status === 'RESERVED' ? '예약됨' : '취소됨'}</td>
                    <td className="nowrap">
                      {r.status !== 'RESERVED' ? null : confirmId === r.reservationId ? (
                        <span className="button-row">
                          <button type="button" className="btn btn-small btn-danger" onClick={() => cancel(r.reservationId)}>
                            취소 확인
                          </button>
                          <button type="button" className="btn btn-small" onClick={() => setConfirmId(null)}>
                            그대로 두기
                          </button>
                        </span>
                      ) : (
                        <span className="button-row">
                          <button
                            type="button"
                            className="btn btn-small"
                            onClick={() => {
                              setEditing(r);
                              setConfirmId(null);
                            }}
                          >
                            변경
                          </button>
                          <button
                            type="button"
                            className="btn btn-small"
                            onClick={() => {
                              setConfirmId(r.reservationId);
                              setEditing(null);
                            }}
                          >
                            취소
                          </button>
                        </span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {list.data && <Pager page={page} limit={LIMIT} total={list.data.total} onChange={setPage} />}
      </div>

      {editing && (
        <EditForm
          key={editing.reservationId}
          reservation={editing}
          onClose={() => setEditing(null)}
          onSaved={() => {
            setDone(`${editing.reservationId}번 예약을 변경했습니다.`);
            setError(null);
            setEditing(null);
            setReloadCount((n) => n + 1);
          }}
        />
      )}
    </div>
  );
}

type EditProps = { reservation: Reservation; onClose: () => void; onSaved: () => void };

// 예약 변경: 방은 그대로 두고 날짜, 시간, 인원, 목적만 바꿉니다.
function EditForm({ reservation, onClose, onSaved }: EditProps) {
  const [date, setDate] = useState(dateOf(reservation.startAt));
  const [start, setStart] = useState(timeOf(reservation.startAt));
  const [end, setEnd] = useState(timeOf(reservation.endAt));
  const [headCount, setHeadCount] = useState(String(reservation.headCount));
  const [purpose, setPurpose] = useState(reservation.purpose);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<ApiError | null>(null);

  async function save(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await api.changeReservation(reservation.reservationId, {
        headCount: headCount === '' ? null : Number(headCount),
        purpose,
        startAt: toRequestDateTime(date, start),
        endAt: toRequestDateTime(date, end)
      });
      onSaved();
    } catch (e) {
      setError(toApiError(e));
      setBusy(false);
    }
  }

  return (
    <form className="panel form-stack" onSubmit={save}>
      <h2>
        {reservation.reservationId}번 예약 변경 ({reservation.roomName})
      </h2>
      <div className="field-grid">
        <div className="field">
          <label htmlFor="edit-date">날짜</label>
          <input id="edit-date" type="date" value={date} onChange={(e) => setDate(e.target.value)} />
        </div>
        <div className="field">
          <label htmlFor="edit-start">시작 시각</label>
          <input id="edit-start" type="time" value={start} onChange={(e) => setStart(e.target.value)} />
        </div>
        <div className="field">
          <label htmlFor="edit-end">끝 시각</label>
          <input id="edit-end" type="time" value={end} onChange={(e) => setEnd(e.target.value)} />
        </div>
        <div className="field">
          <label htmlFor="edit-count">인원</label>
          <input id="edit-count" type="number" value={headCount} onChange={(e) => setHeadCount(e.target.value)} />
        </div>
      </div>
      <div className="field">
        <label htmlFor="edit-purpose">목적</label>
        <input id="edit-purpose" type="text" value={purpose} onChange={(e) => setPurpose(e.target.value)} />
      </div>
      <div className="button-row">
        <button type="submit" className="btn btn-primary" disabled={busy}>
          {busy ? '저장하는 중' : '변경 저장'}
        </button>
        <button type="button" className="btn" onClick={onClose}>
          닫기
        </button>
      </div>
      <ErrorBox error={error} />
    </form>
  );
}
