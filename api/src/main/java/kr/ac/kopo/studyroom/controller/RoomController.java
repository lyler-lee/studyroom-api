package kr.ac.kopo.studyroom.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import kr.ac.kopo.studyroom.dto.FilterDataRequestDto;
import kr.ac.kopo.studyroom.dto.room.*;
import kr.ac.kopo.studyroom.jwt.JwtPrincipal;
import kr.ac.kopo.studyroom.service.RoomService;
import kr.ac.kopo.studyroom.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller 는 "받고 → Service 에 넘기고 → 응답 포장" 만 한다. 규칙 검사는 Service 에서.
 * 권한(조회는 로그인한 누구나, 등록·수정·삭제는 ADMIN)은 SecurityConfig 에서 주소로 정한다.
 */
@Tag(name = "스터디룸 (Room)", description = "조회·검색·시간표는 로그인한 누구나, 등록·수정·삭제는 ADMIN")
@RestController
@RequiredArgsConstructor
@RequestMapping("/rooms")
public class RoomController {

    private final RoomService roomService;

    @Operation(summary = "스터디룸 전체 목록", description = "번호 순서 전체 목록 (페이지 없음)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "data: [{ roomId, name, capacity, location }]"),
            @ApiResponse(responseCode = "401", description = "토큰 없음")
    })
    @GetMapping("/list")
    public ResponseEntity<?> findAllRoom() {
        List<FindAllRoomResponseDto> response = roomService.findAllRoom();
        return ResponseUtil.SUCCESS(response);
    }

    @Operation(summary = "스터디룸 검색 (조건·페이지)", description = """
            조건은 모두 선택입니다. 보내지 않은 조건은 건너뜁니다.

            본문 예: `{"sortData":{"key":"capacity","value":"desc"},"searchTextData":{"keyword":"본관","minCapacity":4,"facilityIds":[1,2],"startAt":"2026-12-01T10:00:00","endAt":"2026-12-01T12:00:00"}}`
            정렬 key: roomId · name · capacity
            """)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "data: { result: [방 + 시설 이름 목록], total }"),
            @ApiResponse(responseCode = "400", description = "INVALID_RESERVATION_TIME (끝이 시작보다 빠름) · page·limit 없음")
    })
    @PostMapping("/search")
    public ResponseEntity<?> searchRoom(
            @Parameter(description = "페이지 번호 (0부터)", example = "0") @RequestParam("page") int page,
            @Parameter(description = "페이지당 개수", example = "10") @RequestParam("limit") int limit,
            @RequestBody FilterDataRequestDto<RoomSearchConditionDto> request) {
        return ResponseUtil.SUCCESS(roomService.search(
                request.getSearchTextData(), request.getSortData(), page, limit));
    }

    @Operation(summary = "스터디룸 하루 시간표", description = "여는 시각부터 닫는 시각까지 한 시간에 한 칸. 예: /rooms/1/timetable?date=2026-12-01")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "data: { roomId, roomName, date, openTime, closeTime, slots: [칸] }"),
            @ApiResponse(responseCode = "400", description = "date 없음·모양 틀림"),
            @ApiResponse(responseCode = "404", description = "NOT_FOUND_ROOM")
    })
    @GetMapping("/{roomId}/timetable")
    public ResponseEntity<?> findTimetable(
            @AuthenticationPrincipal JwtPrincipal loginUser,
            @PathVariable Long roomId,
            @Parameter(description = "날짜", example = "2026-12-01")
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseUtil.SUCCESS(
                roomService.findTimetable(loginUser, roomId, date));
    }

    @Operation(summary = "스터디룸 상세")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "상세"),
            @ApiResponse(responseCode = "404", description = "NOT_FOUND_ROOM")
    })
    @GetMapping("/{roomId}")
    public ResponseEntity<?> findOne(@PathVariable Long roomId) {
        return ResponseUtil.SUCCESS(roomService.findOne(roomId));
    }

    @Operation(summary = "스터디룸 등록 (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "data: { roomId }"),
            @ApiResponse(responseCode = "400", description = "입력 오류 · INVALID_OPEN_HOURS"),
            @ApiResponse(responseCode = "403", description = "ADMIN 아님"),
            @ApiResponse(responseCode = "404", description = "NOT_FOUND_FACILITY"),
            @ApiResponse(responseCode = "409", description = "DUPLICATED_ROOM_NAME")
    })
    @PostMapping("")
    public ResponseEntity<?> addRoom(
            @Valid @RequestBody CreateRoomRequestDto request) {
        CreateRoomResponseDto response = roomService.save(request);
        return ResponseUtil.SUCCESS(response);
    }

    @Operation(summary = "스터디룸 수정 (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "수정 성공 (data 없음)"),
            @ApiResponse(responseCode = "404", description = "NOT_FOUND_ROOM"),
            @ApiResponse(responseCode = "409", description = "DUPLICATED_ROOM_NAME")
    })
    @PutMapping("/{roomId}")
    public ResponseEntity<?> updateRoom(
            @PathVariable Long roomId,
            @Valid @RequestBody UpdateRoomRequestDto request) {
        roomService.updateRoom(roomId, request);
        return ResponseUtil.SUCCESS();
    }

    @Operation(summary = "스터디룸 삭제 (ADMIN)", description = "예약 기록이 있으면 지우지 않습니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "삭제 성공 (data 없음)"),
            @ApiResponse(responseCode = "404", description = "NOT_FOUND_ROOM"),
            @ApiResponse(responseCode = "409", description = "예약 기록이 있는 방")
    })
    @DeleteMapping("/{roomId}")
    public ResponseEntity<?> deleteRoom(@PathVariable Long roomId) {
        roomService.deleteRoom(roomId);
        return ResponseUtil.SUCCESS();
    }
}
