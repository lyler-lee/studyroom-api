package kr.ac.kopo.studyroom.dto.facility;

/** 시설 목록 한 줄 (검색 화면의 체크 상자에 쓴다) */
public record FindAllFacilityResponseDto(Long facilityId, String name) {
}
