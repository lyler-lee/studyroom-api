// 서버가 주는 응답(JSON)의 모양을 그대로 옮겨 적은 타입입니다.
// 날짜와 시각은 모두 글자로 옵니다. 예: "2026-12-01 10:00:00", "09:00:00", "2026-12-01"

export type Role = 'USER' | 'ADMIN';

export type LoginResult = { accessToken: string; expiresInSeconds: number };
export type User = { userId: number; email: string; name: string; role: Role };

export type Facility = { facilityId: number; name: string };

// 목록 응답: result = 이번 페이지 목록, total = 조건에 맞는 전체 건수
export type Page<T> = { result: T[]; total: number };

// 정렬 요청: key = 정렬할 칸 이름, value = asc 또는 desc
export type Sort = { key: string; value: 'asc' | 'desc' };

export type Room = {
  roomId: number;
  name: string;
  capacity: number;
  location: string;
  description: string | null;
  openTime: string;
  closeTime: string;
  facilities: string[];
};

// 스터디룸 검색 조건. 안 쓰는 조건은 빼고 보냅니다.
export type RoomFilter = {
  keyword?: string;
  minCapacity?: number;
  facilityIds?: number[];
  startAt?: string;
  endAt?: string;
};

// 시간표의 한 칸(한 시간). 빈 칸이면 reservationId 와 reserverName 은 null 입니다.
export type TimeSlot = {
  startTime: string;
  endTime: string;
  reserved: boolean;
  reservationId: number | null;
  reserverName: string | null;
  mine: boolean;
};

export type Timetable = {
  roomId: number;
  roomName: string;
  date: string;
  openTime: string;
  closeTime: string;
  slots: TimeSlot[];
};

export type ReservationStatus = 'RESERVED' | 'CANCELED';

export type Reservation = {
  reservationId: number;
  roomId: number;
  roomName: string;
  reserverName: string;
  headCount: number;
  purpose: string;
  startAt: string;
  endAt: string;
  status: ReservationStatus;
};

export type ReservationFilter = { roomId?: number; date?: string; status?: ReservationStatus };

// 예약 변경 요청 본문. 예약하기는 여기에 roomId 가 더 붙습니다.
export type ReservationForm = { headCount: number | null; purpose: string; startAt: string; endAt: string };

export type Notice = {
  noticeId: number;
  title: string;
  pinned: boolean;
  viewCount: number;
  writerName: string;
  createdAt: string;
};

export type NoticeDetail = Notice & { content: string; updatedAt: string };

export type RoomStat = {
  roomId: number;
  roomName: string;
  reservedCount: number;
  canceledCount: number;
  totalHours: number;
};

export type HourStat = { hour: number; count: number };

// 실시간 현황판(WebSocket)으로 서버가 보내는 메시지
export type ReservationEvent = {
  type: 'RESERVATION_CREATED' | 'RESERVATION_CHANGED' | 'RESERVATION_CANCELED';
  reservationId: number;
  roomId: number;
  roomName: string;
  reserverName: string;
  purpose: string;
  startAt: string;
  endAt: string;
};

export type BoardMessage =
  | { type: ReservationEvent['type']; roomId: number; data: ReservationEvent; sentAt: string }
  | { type: 'OCCUPANCY'; roomId: number; data: { roomId: number; count: number }; sentAt: string };

// 통신 기록 패널의 한 줄. HTTP 요청 한 번 또는 WebSocket 메시지 한 건입니다.
export type HttpLog = {
  kind: 'HTTP';
  method: string;
  path: string;
  status: number; // 응답을 받지 못하면 0
  ms: number;
  requestBody?: unknown;
  responseBody?: unknown;
};

export type WsLog = { kind: 'WS'; type: string; summary: string; body?: unknown };

export type NewLog = HttpLog | WsLog;
export type LogEntry = NewLog & { id: number; time: string };
