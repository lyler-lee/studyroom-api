package kr.ac.kopo.studyroom.dto.stats;

/** 방별 이용 통계 한 줄 (기간 안의 예약 건수·취소 건수·이용 시간 합계) */
public record RoomUsageStatResponseDto(
        Long roomId,
        String roomName,
        long reservedCount,
        long canceledCount,
        long totalHours
) {}
