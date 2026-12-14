package kr.ac.kopo.studyroom.dto.room;

import kr.ac.kopo.studyroom.domain.Facility;
import kr.ac.kopo.studyroom.domain.Room;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/** 상세. 엔티티를 받아 필요한 칸만 옮겨 담는다 */
@Getter
public class FindOneRoomResponseDto {
    private final Long roomId;
    private final String name;
    private final Integer capacity;
    private final String location;
    private final String description;
    private final LocalTime openTime;
    private final LocalTime closeTime;
    private final List<String> facilities;
    private final String createdBy;
    private final LocalDateTime createdAt;

    public FindOneRoomResponseDto(Room room) {
        this.roomId = room.getRoomId();
        this.name = room.getName();
        this.capacity = room.getCapacity();
        this.location = room.getLocation();
        this.description = room.getDescription();
        this.openTime = room.getOpenTime();
        this.closeTime = room.getCloseTime();
        // Set<Facility> → 시설 번호 순서로 이름만 뽑은 List<String> (LAZY 라서 여기서 room_facilities 를 읽는다)
        this.facilities = room.getFacilities().stream()
                .sorted(Comparator.comparing(Facility::getFacilityId))
                .map(Facility::getName)
                .toList();
        this.createdBy = room.getCreatedBy();
        this.createdAt = room.getCreatedAt();
    }
}
