package kr.ac.kopo.studyroom.dto.room;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 스터디룸 검색 조건 (모두 선택). FilterDataRequestDto<RoomSearchConditionDto> 의 searchTextData.
 *  keyword     이름 또는 위치에 들어 있는 글자
 *  minCapacity 이 인원 이상 들어가는 방
 *  facilityIds 이 시설이 "모두" 있는 방
 *  startAt·endAt 둘 다 주면, 그 시간에 운영 중이고 예약이 비어 있는 방만
 */
public record RoomSearchConditionDto(
        String keyword,
        Integer minCapacity,
        List<Long> facilityIds,
        LocalDateTime startAt,
        LocalDateTime endAt
) {
    /** 조건을 하나도 보내지 않았을 때 쓰는 빈 조건 */
    public static final RoomSearchConditionDto EMPTY =
            new RoomSearchConditionDto(null, null, null, null, null);
}
