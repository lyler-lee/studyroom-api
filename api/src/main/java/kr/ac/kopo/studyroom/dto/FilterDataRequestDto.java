package kr.ac.kopo.studyroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 목록 API(예: POST /reservations/list)의 요청 본문.
 * { "sortData": {"key":"startAt","value":"desc"}, "searchTextData": { 화면별 검색 조건 } }
 * T 자리에 화면마다 다른 검색 조건 DTO 가 들어간다 (예: ReservationSearchConditionDto).
 */
@Getter
@NoArgsConstructor
public class FilterDataRequestDto<T> {
    private SortDataDto sortData;
    private T searchTextData;
}
