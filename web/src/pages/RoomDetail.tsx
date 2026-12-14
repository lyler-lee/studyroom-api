import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { api } from '../api';
import type { ApiError } from '../api';
import { ErrorBox } from '../components/ErrorBox';
import { hhmm, plusOneHour, toRequestDateTime } from '../format';
import type { BoardMessage, Room, TimeSlot } from '../types';
import { toApiError, useLoad } from '../useLoad';

type Props = {
  room: Room;
  date: string;
  onDateChange: (date: string) => void;
  suggestedStart: string; // 검색에서 고른 시간이 있으면 예약 칸에 미리 채웁니다.
  suggestedEnd: string;
  boardEvent: BoardMessage | null;
};

// 방 하나의 하루 시간표와 예약하기
export function RoomDetail({ room, date, onDateChange, suggestedStart, suggestedEnd, boardEvent }: Props) {
  const [start, setStart] = useState(suggestedStart);
  const [end, setEnd] = useState(suggestedEnd);
  const [headCount, setHeadCount] = useState('2');
  const [purpose, setPurpose] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<ApiError | null>(null);
  const [done, setDone] = useState<string | null>(null);
  const [reloadCount, setReloadCount] = useState(0);

  // 실시간 반영: 이 방의 예약이 생기거나 바뀌거나 취소됐다는 메시지가 오면 시간표를 다시 불러옵니다.
  useEffect(() => {
    if (boardEvent && boardEvent.roomId === room.roomId) setReloadCount((n) => n + 1);
  }, [boardEvent, room.roomId]);

  // 내가 예약한 직후에는 "예약 응답"과 "실시간 메시지"가 거의 동시에 옵니다. 0.15초 안의 요청은 한 번으로 합칩니다.
  const timetable = useLoad(() => api.timetable(room.roomId, date), [room.roomId, date, reloadCount], 150);

  function pick(slot: TimeSlot) {
    setStart(hhmm(slot.startTime));
    setEnd(hhmm(slot.endTime));
    setDone(null);
    setError(null);
  }

  async function reserve(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    setDone(null);
    try {
      // 값이 맞는지는 화면에서 따지지 않고 그대로 보냅니다. 규칙 검사는 서버가 합니다.
      const result = await api.reserve(room.roomId, {
        headCount: headCount === '' ? null : Number(headCount),
        purpose,
        startAt: toRequestDateTime(date, start),
        endAt: toRequestDateTime(date, end)
      });
      setDone(`예약했습니다. 예약 번호는 ${result.reservationId}번입니다.`);
      setReloadCount((n) => n + 1);
    } catch (e) {
      setError(toApiError(e));
    } finally {
      setBusy(false);
    }
  }

  // 예약 칸에서 고른 시간 안에 들어가는 칸인지 (시간표에 표시하려고)
  function isPicked(slot: TimeSlot): boolean {
    return start !== '' && end !== '' && hhmm(slot.startTime) >= start && hhmm(slot.endTime) <= end;
  }

  return (
    <div className="panel detail-panel">
      <div className="section-head">
        <h2>{room.name} 시간표</h2>
        {timetable.loading && <span className="muted">불러오는 중</span>}
      </div>
      <p className="muted">
        정원 {room.capacity}명, {room.location}, 운영 {hhmm(room.openTime)}~{hhmm(room.closeTime)}
        {room.description ? `, ${room.description}` : ''}
      </p>

      <div className="field field-inline">
        <label htmlFor="view-date">날짜</label>
        <input id="view-date" type="date" value={date} onChange={(e) => onDateChange(e.target.value)} />
      </div>

      <ErrorBox error={timetable.error} />

      {timetable.data && (
        <>
          <ul className="slot-legend" aria-label="칸 색 설명">
            <li>
              <span className="swatch slot-free" />빈 칸
            </li>
            <li>
              <span className="swatch slot-taken" />
              예약됨
            </li>
            <li>
              <span className="swatch slot-mine" />내 예약
            </li>
            <li>
              <span className="swatch slot-picked" />
              고른 시간
            </li>
          </ul>

          <ol className="slots">
            {timetable.data.slots.map((slot) => {
              const state = slot.mine ? 'slot-mine' : slot.reserved ? 'slot-taken' : isPicked(slot) ? 'slot-picked' : 'slot-free';
              return (
                <li key={slot.startTime}>
                  <button type="button" className={`slot ${state}`} disabled={slot.reserved} onClick={() => pick(slot)}>
                    <span className="slot-time">
                      {hhmm(slot.startTime)}~{hhmm(slot.endTime)}
                    </span>
                    <span className="slot-who">{slot.mine ? '내 예약' : slot.reserved ? slot.reserverName : '빈 칸'}</span>
                  </button>
                </li>
              );
            })}
          </ol>
        </>
      )}

      <form className="reserve-form" onSubmit={reserve}>
        <h3>예약하기</h3>
        <p className="muted small">
          빈 칸을 누르면 시작 시각이 채워집니다. 값이 맞는지는 서버가 검사하고, 틀리면 서버가 준 문장이 그대로 나옵니다.
        </p>
        <div className="field-grid">
          <div className="field">
            <label htmlFor="reserve-start">시작 시각</label>
            <input
              id="reserve-start"
              type="time"
              value={start}
              onChange={(e) => {
                setStart(e.target.value);
                if (e.target.value && !end) setEnd(plusOneHour(e.target.value));
              }}
            />
          </div>
          <div className="field">
            <label htmlFor="reserve-end">끝 시각</label>
            <input id="reserve-end" type="time" value={end} onChange={(e) => setEnd(e.target.value)} />
          </div>
          <div className="field">
            <label htmlFor="reserve-count">인원</label>
            <input id="reserve-count" type="number" value={headCount} onChange={(e) => setHeadCount(e.target.value)} />
          </div>
        </div>
        <div className="field">
          <label htmlFor="reserve-purpose">목적</label>
          <input id="reserve-purpose" type="text" value={purpose} onChange={(e) => setPurpose(e.target.value)} />
        </div>
        <button type="submit" className="btn btn-primary" disabled={busy}>
          {busy ? '예약하는 중' : '예약하기'}
        </button>
        {done && (
          <p className="done-line" role="status">
            {done}
          </p>
        )}
        <ErrorBox error={error} />
      </form>
    </div>
  );
}
