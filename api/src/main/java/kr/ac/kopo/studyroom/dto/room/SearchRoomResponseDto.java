package kr.ac.kopo.studyroom.dto.room;

import kr.ac.kopo.studyroom.domain.Room;

import java.time.LocalTime;
import java.util.List;

/** 검색 결과 한 줄. 방 정보에 시설 이름 목록을 붙인다 */
public record SearchRoomResponseDto(
        Long roomId,
        String name,
        Integer capacity,
        String location,
        String description,
        LocalTime openTime,
        LocalTime closeTime,
        List<String> facilities
) {
    public SearchRoomResponseDto(Room room, List<String> facilities) {
        this(room.getRoomId(), room.getName(), room.getCapacity(), room.getLocation(),
                room.getDescription(), room.getOpenTime(), room.getCloseTime(), facilities);
    }
}
