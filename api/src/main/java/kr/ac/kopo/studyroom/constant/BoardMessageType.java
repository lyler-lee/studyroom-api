package kr.ac.kopo.studyroom.constant;

/** 실시간 현황판(WebSocket)으로 화면에 보내는 메시지의 종류 */
public enum BoardMessageType {
    RESERVATION_CREATED,    // 누군가 예약함
    RESERVATION_CHANGED,    // 예약 시간이 바뀜
    RESERVATION_CANCELED,   // 예약이 취소됨
    OCCUPANCY               // 재실 센서가 보낸 값 (방에 지금 몇 명 있나)
}
