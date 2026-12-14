package kr.ac.kopo.studyroom.dto.room;

/** "몇 번 방에 무슨 시설" 한 줄. 검색 결과에 시설 이름을 붙일 때 @Query 가 만들어 준다 */
public record RoomFacilityNameDto(Long roomId, String facilityName) {
}
