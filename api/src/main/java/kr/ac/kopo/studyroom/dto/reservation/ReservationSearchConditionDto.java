package kr.ac.kopo.studyroom.dto.reservation;

import kr.ac.kopo.studyroom.constant.ReservationStatus;

import java.time.LocalDate;

/** 예약 목록 검색 조건 (모두 선택). FilterDataRequestDto<ReservationSearchConditionDto> 의 searchTextData */
public record ReservationSearchConditionDto(Long roomId, LocalDate date, ReservationStatus status) {
}
