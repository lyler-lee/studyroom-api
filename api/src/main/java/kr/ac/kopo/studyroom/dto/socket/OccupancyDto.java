package kr.ac.kopo.studyroom.dto.socket;

/** 재실 센서가 보내는 값: 몇 번 방에 지금 몇 명 있나 */
public record OccupancyDto(Long roomId, Integer count) {
}
