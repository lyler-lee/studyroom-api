import type { BoardMessage } from './types';

// 기본 데이터의 예약이 2026-12-01 ~ 2026-12-03 에 있어서, 날짜 기본값을 여기에 맞춥니다.
export const DEFAULT_DATE = '2026-12-01';

// "09:00:00" → "09:00"
export function hhmm(time: string): string {
  return time.slice(0, 5);
}

// "2026-12-01 10:00:00" → "2026-12-01"
export function dateOf(dateTime: string): string {
  return dateTime.slice(0, 10);
}

// "2026-12-01 10:00:00" → "10:00"
export function timeOf(dateTime: string): string {
  return dateTime.slice(11, 16);
}

// 요청에 넣을 모양으로 바꿉니다. ("2026-12-01", "10:00") → "2026-12-01T10:00:00"
export function toRequestDateTime(date: string, time: string): string {
  return `${date}T${time}:00`;
}

// "10:00" 에 한 시간을 더합니다. 23시 다음은 없으므로 23:00 에서 멈춥니다.
export function plusOneHour(time: string): string {
  const hour = Math.min(Number(time.slice(0, 2)) + 1, 23);
  return `${String(hour).padStart(2, '0')}:00`;
}

// 예약 기간을 한 줄로. "2026-12-01 10:00~12:00"
export function periodText(startAt: string, endAt: string): string {
  return `${dateOf(startAt)} ${timeOf(startAt)}~${timeOf(endAt)}`;
}

// WebSocket 메시지를 사람이 읽는 한 줄로 바꿉니다. 통신 기록과 알림에 같이 씁니다.
export function describeBoardMessage(message: BoardMessage): string {
  if (message.type === 'OCCUPANCY') {
    return `${message.data.roomId}번 방 지금 ${message.data.count}명`;
  }
  const event = message.data;
  const action =
    message.type === 'RESERVATION_CREATED' ? '예약' : message.type === 'RESERVATION_CHANGED' ? '예약 변경' : '예약 취소';
  const day = `${Number(event.startAt.slice(5, 7))}월 ${Number(event.startAt.slice(8, 10))}일`;
  return `${event.reserverName} 님이 ${event.roomName} ${day} ${timeOf(event.startAt)}~${timeOf(event.endAt)} ${action}`;
}

// JSON 을 줄바꿈과 들여쓰기를 넣어 보기 좋게 만듭니다.
export function prettyJson(value: unknown): string {
  return typeof value === 'string' ? value : JSON.stringify(value, null, 2);
}
