package kr.ac.kopo.studyroom.dto.room;

/** 목록 한 줄. RoomRepository 의 @Query 에 적은 select new 가 이 생성자로 바로 만든다 (칸 순서가 같아야 함) */
public record FindAllRoomResponseDto(
        Long roomId,
        String name,
        Integer capacity,
        String location
) {}
