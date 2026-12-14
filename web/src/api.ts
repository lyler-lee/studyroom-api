// 화면이 서버로 보내는 모든 HTTP 요청은 이 파일의 request() 하나를 지나갑니다.
import { addLog } from './log';
import type { Facility, HourStat, LoginResult, Notice, NoticeDetail, Page } from './types';
import type { Reservation, ReservationFilter, ReservationForm, Room, RoomFilter } from './types';
import type { RoomStat, Sort, Timetable, User } from './types';

// API 서버 주소. web/.env 에 VITE_API_BASE_URL 이 없으면 내 PC의 8080번을 씁니다.
export const API_BASE_URL: string = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

// 로그인 토큰은 sessionStorage 에 둡니다. 창마다 따로 저장되어서 두 창에 서로 다른 계정으로 로그인할 수 있습니다.
export const getToken = () => sessionStorage.getItem('accessToken');
export function setToken(token: string | null) {
  if (token) sessionStorage.setItem('accessToken', token);
  else sessionStorage.removeItem('accessToken');
}

// 실패한 요청 하나. request = "POST /reservations", status = HTTP 상태 코드(응답이 없으면 0),
// code = 서버가 정한 오류 이름, ko = 화면에 보여 줄 문장, detail = 덧붙인 설명(없으면 null)
export class ApiError extends Error {
  constructor(
    public request: string, public status: number, public code: string,
    public ko: string, public detail: string | null = null
  ) {
    super(ko);
  }
}

// 401(토큰 없음, 만료)을 받으면 부를 함수. App 이 로그아웃 처리를 여기에 등록해 둡니다.
let onUnauthorized = () => {};
export function setUnauthorizedHandler(handler: () => void) {
  onUnauthorized = handler;
}

export async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  const name = `${method} ${path}`; // 오류에 적어 둘 요청 이름. 예: "POST /reservations"

  // 1) 헤더: 본문이 있으면 JSON 이라고 알리고, 로그인한 뒤라면 토큰을 붙입니다.
  const headers: Record<string, string> = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const token = getToken();
  if (token) headers['Authorization'] = `Bearer ${token}`;

  // 2) 보내기. 서버가 꺼져 있으면 응답 자체가 없어서 catch 로 갑니다 (상태 코드 0 으로 기록).
  const startedAt = performance.now();
  const elapsed = () => Math.round(performance.now() - startedAt);
  let response: Response;
  try {
    const text = body === undefined ? undefined : JSON.stringify(body);
    response = await fetch(API_BASE_URL + path, { method, headers, body: text });
  } catch {
    addLog({ kind: 'HTTP', method, path, status: 0, ms: elapsed(), requestBody: body });
    const ko = `API 서버(${API_BASE_URL})에서 응답이 없습니다. 서버가 켜져 있는지 확인하세요.`;
    throw new ApiError(name, 0, 'NO_RESPONSE', ko);
  }

  // 3) 공통 응답 {status, code, data} 를 읽고, 통신 기록에 한 줄 남깁니다.
  const json = await response.json().catch(() => null);
  const status = response.status;
  addLog({ kind: 'HTTP', method, path, status, ms: elapsed(), requestBody: body, responseBody: json });

  // 4) 실패면 서버가 준 code, ko, detail 을 담아 던지고, 성공이면 data 만 꺼내 돌려줍니다.
  if (!response.ok || json?.status !== 'SUCCESS') {
    if (status === 401) onUnauthorized();
    const error = json?.data ?? {};
    const ko = error.ko ?? '서버가 약속한 모양으로 답하지 않았습니다.';
    throw new ApiError(name, status, error.code ?? 'UNKNOWN_ERROR', ko, error.detail ?? null);
  }
  return json.data as T;
}

// 목록 요청에 쓰는 두 가지: 주소 뒤에 붙는 페이지 정보(page 는 0부터)와, 본문에 담는 정렬과 검색 조건
const paging = (page: number, limit: number) => `?page=${page}&limit=${limit}`;
const listBody = (sort: Sort, filter: object) => ({ sortData: sort, searchTextData: filter });

// 주소별 함수. 화면 쪽 코드는 주소를 직접 쓰지 않고 이 함수들만 부릅니다.
export const api = {
  login: (email: string, password: string) =>
    request<LoginResult>('POST', '/auth/login', { email, password }),
  userInfo: () => request<User>('GET', '/auth/user-info'),
  facilities: () => request<Facility[]>('GET', '/facilities/list'),
  searchRooms: (filter: RoomFilter, sort: Sort, page: number, limit: number) =>
    request<Page<Room>>('POST', `/rooms/search${paging(page, limit)}`, listBody(sort, filter)),
  timetable: (roomId: number, date: string) =>
    request<Timetable>('GET', `/rooms/${roomId}/timetable?date=${date}`),
  reserve: (roomId: number, form: ReservationForm) =>
    request<{ reservationId: number }>('POST', '/reservations', Object.assign({ roomId }, form)),
  reservations: (filter: ReservationFilter, sort: Sort, page: number, limit: number) =>
    request<Page<Reservation>>('POST', `/reservations/list${paging(page, limit)}`, listBody(sort, filter)),
  changeReservation: (id: number, form: ReservationForm) => request<void>('PUT', `/reservations/${id}`, form),
  cancelReservation: (id: number) => request<void>('PUT', `/reservations/${id}/cancel`),
  notices: (page: number, limit: number) =>
    request<Page<Notice>>('POST', `/notices/list${paging(page, limit)}`, {}),
  notice: (id: number) => request<NoticeDetail>('GET', `/notices/${id}`),
  roomStats: (from: string, to: string) => request<RoomStat[]>('GET', `/stats/rooms?from=${from}&to=${to}`),
  hourStats: (from: string, to: string) => request<HourStat[]>('GET', `/stats/hours?from=${from}&to=${to}`)
};
