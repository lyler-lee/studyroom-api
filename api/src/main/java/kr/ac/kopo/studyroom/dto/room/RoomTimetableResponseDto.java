package kr.ac.kopo.studyroom.dto.room;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** 방 하나의 하루 시간표. slots 는 여는 시각부터 닫는 시각까지 한 시간에 한 칸 */
public record RoomTimetableResponseDto(
        Long roomId,
        String roomName,
        LocalDate date,
        LocalTime openTime,
        LocalTime closeTime,
        List<TimeSlotDto> slots
) {}
