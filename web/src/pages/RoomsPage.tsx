import { useRef, useState } from 'react';
import type { FormEvent } from 'react';
import { api } from '../api';
import { ErrorBox } from '../components/ErrorBox';
import { Pager } from '../components/Pager';
import { DEFAULT_DATE, hhmm, toRequestDateTime } from '../format';
import type { BoardMessage, Room, RoomFilter, Sort } from '../types';
import { useLoad } from '../useLoad';
import { RoomDetail } from './RoomDetail';

const LIMIT = 6;

// 정렬 선택지. 서버가 받는 key 는 roomId, name, capacity 세 가지입니다.
const SORTS: { label: string; sort: Sort }[] = [
  { label: '방 번호순', sort: { key: 'roomId', value: 'asc' } },
  { label: '이름순', sort: { key: 'name', value: 'asc' } },
  { label: '정원 많은 순', sort: { key: 'capacity', value: 'desc' } },
  { label: '정원 적은 순', sort: { key: 'capacity', value: 'asc' } }
];

// 검색 칸에 적어 둔 값 (화면용). "검색"을 눌러야 서버로 보냅니다.
type Conditions = {
  keyword: string;
  minCapacity: string;
  facilityIds: number[];
  onlyFree: boolean;
  date: string;
  start: string;
  end: string;
  sortIndex: number;
};

const EMPTY: Conditions = {
  keyword: '',
  minCapacity: '',
  facilityIds: [],
  onlyFree: false,
  date: DEFAULT_DATE,
  start: '10:00',
  end: '12:00',
  sortIndex: 0
};

// 화면의 검색 칸을 서버가 받는 검색 조건으로 바꿉니다. 비어 있는 조건은 아예 넣지 않습니다.
function toFilter(c: Conditions): RoomFilter {
  const filter: RoomFilter = {};
  if (c.keyword.trim()) filter.keyword = c.keyword.trim();
  if (c.minCapacity) filter.minCapacity = Number(c.minCapacity);
  if (c.facilityIds.length > 0) filter.facilityIds = c.facilityIds;
  if (c.onlyFree) {
    filter.startAt = toRequestDateTime(c.date, c.start);
    filter.endAt = toRequestDateTime(c.date, c.end);
  }
  return filter;
}

type Props = {
  occupancy: Record<number, number>; // 방 번호 → 센서가 보낸 "지금 몇 명"
  boardEvent: BoardMessage | null; // 마지막으로 받은 예약 메시지
};

export function RoomsPage({ occupancy, boardEvent }: Props) {
  const [form, setForm] = useState<Conditions>(EMPTY);
  const [applied, setApplied] = useState<Conditions>(EMPTY);
  const [page, setPage] = useState(0);
  const [selected, setSelected] = useState<Room | null>(null);
  const [viewDate, setViewDate] = useState(DEFAULT_DATE);
  const listRef = useRef<HTMLElement>(null);
  const detailRef = useRef<HTMLElement>(null);

  const facilities = useLoad(() => api.facilities(), []);
  const rooms = useLoad(() => api.searchRooms(toFilter(applied), SORTS[applied.sortIndex].sort, page, LIMIT), [applied, page]);

  function change(patch: Partial<Conditions>) {
    setForm((prev) => ({ ...prev, ...patch }));
  }

  function toggleFacility(facilityId: number) {
    const has = form.facilityIds.includes(facilityId);
    change({ facilityIds: has ? form.facilityIds.filter((id) => id !== facilityId) : [...form.facilityIds, facilityId] });
  }

  function search(event: FormEvent) {
    event.preventDefault();
    setApplied({ ...form });
    setPage(0);
    // "이 시간에 빈 방만"으로 찾았다면 시간표도 같은 날짜를 보여 줍니다.
    if (form.onlyFree && form.date) setViewDate(form.date);
  }

  function reset() {
    setForm(EMPTY);
    setApplied({ ...EMPTY });
    setPage(0);
  }

  function select(room: Room) {
    setSelected(room);
    // 화면이 좁아 시간표가 목록 아래에 놓였을 때만 그쪽으로 내려갑니다.
    const list = listRef.current;
    const detail = detailRef.current;
    if (list && detail && detail.offsetTop > list.offsetTop) detail.scrollIntoView({ block: 'start' });
  }

  return (
    <div className="page">
      <h1>스터디룸 찾기</h1>

      <form className="panel search-form" onSubmit={search}>
        <div className="field-grid">
          <div className="field">
            <label htmlFor="search-keyword">키워드 (이름 또는 위치)</label>
            <input id="search-keyword" type="text" value={form.keyword} onChange={(e) => change({ keyword: e.target.value })} />
          </div>
          <div className="field">
            <label htmlFor="search-capacity">최소 인원</label>
            <input
              id="search-capacity"
              type="number"
              min={1}
              value={form.minCapacity}
              onChange={(e) => change({ minCapacity: e.target.value })}
            />
          </div>
          <div className="field">
            <label htmlFor="search-sort">정렬</label>
            <select id="search-sort" value={form.sortIndex} onChange={(e) => change({ sortIndex: Number(e.target.value) })}>
              {SORTS.map((option, index) => (
                <option key={option.label} value={index}>
                  {option.label}
                </option>
              ))}
            </select>
          </div>
        </div>

        <fieldset className="check-group">
          <legend>시설 (고른 시설이 모두 있는 방)</legend>
          {facilities.data?.map((facility) => (
            <label key={facility.facilityId} className="check">
              <input
                type="checkbox"
                checked={form.facilityIds.includes(facility.facilityId)}
                onChange={() => toggleFacility(facility.facilityId)}
              />
              {facility.name}
            </label>
          ))}
          {facilities.loading && <span className="muted">불러오는 중</span>}
          {facilities.error && <span className="muted">시설 목록을 불러오지 못했습니다.</span>}
        </fieldset>

        <fieldset className="check-group">
          <legend>시간</legend>
          <label className="check">
            <input type="checkbox" checked={form.onlyFree} onChange={(e) => change({ onlyFree: e.target.checked })} />
            이 시간에 빈 방만
          </label>
          <div className="inline-fields">
            <div className="field">
              <label htmlFor="search-date">날짜</label>
              <input
                id="search-date"
                type="date"
                value={form.date}
                disabled={!form.onlyFree}
                onChange={(e) => change({ date: e.target.value })}
              />
            </div>
            <div className="field">
              <label htmlFor="search-start">시작 시각</label>
              <input
                id="search-start"
                type="time"
                value={form.start}
                disabled={!form.onlyFree}
                onChange={(e) => change({ start: e.target.value })}
              />
            </div>
            <div className="field">
              <label htmlFor="search-end">끝 시각</label>
              <input
                id="search-end"
                type="time"
                value={form.end}
                disabled={!form.onlyFree}
                onChange={(e) => change({ end: e.target.value })}
              />
            </div>
          </div>
        </fieldset>

        <div className="button-row">
          <button type="submit" className="btn btn-primary">
            검색
          </button>
          <button type="button" className="btn" onClick={reset}>
            조건 지우기
          </button>
        </div>
        <ErrorBox error={facilities.error} />
      </form>

      <div className="split">
        <section className="split-list" ref={listRef} aria-label="검색 결과">
          <div className="section-head">
            <h2>검색 결과</h2>
            {rooms.loading && <span className="muted">불러오는 중</span>}
          </div>
          <ErrorBox error={rooms.error} />

          {rooms.data && rooms.data.result.length === 0 && (
            <p className="empty">조건에 맞는 방이 없습니다. 조건을 줄여서 다시 검색해 보세요.</p>
          )}

          {rooms.data && rooms.data.result.length > 0 && (
            <ul className="room-list">
              {rooms.data.result.map((room) => (
                <li key={room.roomId}>
                  <button
                    type="button"
                    className={`room-card ${selected?.roomId === room.roomId ? 'is-selected' : ''}`}
                    aria-pressed={selected?.roomId === room.roomId}
                    onClick={() => select(room)}
                  >
                    <span className="room-top">
                      <strong className="room-name">{room.name}</strong>
                      {occupancy[room.roomId] === undefined ? (
                        <span className="live live-none">센서 값 없음</span>
                      ) : (
                        <span className="live">지금 {occupancy[room.roomId]}명</span>
                      )}
                    </span>
                    <span className="room-meta">
                      정원 {room.capacity}명 · {room.location}
                    </span>
                    <span className="room-meta">
                      운영 {hhmm(room.openTime)}~{hhmm(room.closeTime)}
                    </span>
                    <span className="chips">
                      {room.facilities.map((name) => (
                        <span key={name} className="chip">
                          {name}
                        </span>
                      ))}
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          )}

          {rooms.data && <Pager page={page} limit={LIMIT} total={rooms.data.total} onChange={setPage} />}
        </section>

        <section className="split-detail" ref={detailRef} aria-label="시간표와 예약">
          {selected ? (
            <RoomDetail
              key={selected.roomId}
              room={selected}
              date={viewDate}
              onDateChange={setViewDate}
              suggestedStart={applied.onlyFree ? applied.start : ''}
              suggestedEnd={applied.onlyFree ? applied.end : ''}
              boardEvent={boardEvent}
            />
          ) : (
            <div className="panel placeholder">
              <h2>시간표</h2>
              <p className="muted">검색 결과에서 방을 고르면 그 방의 하루 시간표가 여기에 나옵니다.</p>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
