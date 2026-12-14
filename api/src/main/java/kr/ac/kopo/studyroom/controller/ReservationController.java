package kr.ac.kopo.studyroom.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kr.ac.kopo.studyroom.dto.FilterDataRequestDto;
import kr.ac.kopo.studyroom.dto.reservation.CreateReservationRequestDto;
import kr.ac.kopo.studyroom.dto.reservation.ReservationSearchConditionDto;
import kr.ac.kopo.studyroom.dto.reservation.UpdateReservationRequestDto;
import kr.ac.kopo.studyroom.jwt.JwtPrincipal;
import kr.ac.kopo.studyroom.service.ReservationService;
import kr.ac.kopo.studyroom.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "예약 (Reservation)", description = "예약하기 · 목록(USER 는 내 예약만) · 상세 · 변경 · 취소")
@RestController
@RequiredArgsConstructor
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @Operation(summary = "예약하기", description = "예약자는 토큰의 사용자입니다. 시간이 겹치면 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "data: { reservationId }"),
            @ApiResponse(responseCode = "400", description = "INVALID_RESERVATION_TIME · INVALID_TIME_UNIT · OUT_OF_OPEN_HOURS · OVER_CAPACITY · 입력 오류"),
            @ApiResponse(responseCode = "404", description = "NOT_FOUND_ROOM"),
            @ApiResponse(responseCode = "409", description = "RESERVATION_TIME_CONFLICT")
    })
    @PostMapping("")
    public ResponseEntity<?> addReservation(@AuthenticationPrincipal JwtPrincipal loginUser,
                                            @Valid @RequestBody CreateReservationRequestDto request) {
        return ResponseUtil.SUCCESS(reservationService.save(loginUser, request));
    }

    @Operation(summary = "예약 목록 (검색·페이지)", description = """
            ADMIN 은 전체, USER 는 내 예약만 나옵니다.

            본문 예: `{"sortData":{"key":"startAt","value":"asc"},"searchTextData":{"roomId":1,"date":"2026-12-01","status":"RESERVED"}}`
            정렬 key: reservationId · startAt · roomName
            """)
    @PostMapping("/list")
    public ResponseEntity<?> findAllReservation(@AuthenticationPrincipal JwtPrincipal loginUser,
                                                @Parameter(description = "페이지 번호 (0부터)", example = "0") @RequestParam("page") int page,
                                                @Parameter(description = "페이지당 개수", example = "10") @RequestParam("limit") int limit,
                                                @RequestBody FilterDataRequestDto<ReservationSearchConditionDto> request) {
        return ResponseUtil.SUCCESS(reservationService.findAll(
                loginUser, request.getSearchTextData(), request.getSortData(), page, limit));
    }

    @Operation(summary = "예약 상세", description = "내 예약이 아니면 403 (ADMIN 은 모두)")
    @GetMapping("/{reservationId}")
    public ResponseEntity<?> findOne(@AuthenticationPrincipal JwtPrincipal loginUser, @PathVariable Long reservationId) {
        return ResponseUtil.SUCCESS(reservationService.findOne(loginUser, reservationId));
    }

    @Operation(summary = "예약 변경", description = "인원·목적·시간을 바꿉니다 (방은 그대로). 규칙은 예약하기와 같고, 겹침 검사에서 자기 자신은 뺍니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "변경 성공 (data 없음)"),
            @ApiResponse(responseCode = "400", description = "INVALID_RESERVATION_TIME · INVALID_TIME_UNIT · OUT_OF_OPEN_HOURS · OVER_CAPACITY"),
            @ApiResponse(responseCode = "403", description = "FORBIDDEN_ACCESS"),
            @ApiResponse(responseCode = "409", description = "RESERVATION_TIME_CONFLICT · ALREADY_CANCELED")
    })
    @PutMapping("/{reservationId}")
    public ResponseEntity<?> change(@AuthenticationPrincipal JwtPrincipal loginUser, @PathVariable Long reservationId,
                                    @Valid @RequestBody UpdateReservationRequestDto request) {
        reservationService.change(loginUser, reservationId, request);
        return ResponseUtil.SUCCESS();
    }

    @Operation(summary = "예약 취소", description = "행을 지우지 않고 status 를 CANCELED 로 바꿉니다. 이미 취소면 409.")
    @PutMapping("/{reservationId}/cancel")
    public ResponseEntity<?> cancel(@AuthenticationPrincipal JwtPrincipal loginUser, @PathVariable Long reservationId) {
        reservationService.cancel(loginUser, reservationId);
        return ResponseUtil.SUCCESS();
    }
}
