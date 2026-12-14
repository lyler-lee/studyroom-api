package kr.ac.kopo.studyroom.dto.stats;

/** 시작 시각별 예약 건수 한 줄. hour 10 = 10시에 시작한 예약 */
public record HourStatResponseDto(Integer hour, Long count) {
}
