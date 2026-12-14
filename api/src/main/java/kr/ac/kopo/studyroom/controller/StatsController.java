package kr.ac.kopo.studyroom.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.ac.kopo.studyroom.service.StatsService;
import kr.ac.kopo.studyroom.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Tag(name = "통계 (Stats)", description = "ADMIN 전용. 기간(from ~ to, 둘 다 포함) 안에 시작한 예약을 센다")
@RestController
@RequiredArgsConstructor
@RequestMapping("/stats")
public class StatsController {

    private final StatsService statsService;

    @Operation(summary = "방별 이용 통계 (ADMIN)", description = "예: /stats/rooms?from=2026-12-01&to=2026-12-03 · 이용 시간이 많은 방부터")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "data: [{ roomId, roomName, reservedCount, canceledCount, totalHours }]"),
            @ApiResponse(responseCode = "400", description = "INVALID_PERIOD · 날짜 모양 틀림"),
            @ApiResponse(responseCode = "403", description = "ADMIN 아님")
    })
    @GetMapping("/rooms")
    public ResponseEntity<?> findRoomUsage(
            @Parameter(example = "2026-12-01") @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(example = "2026-12-03") @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseUtil.SUCCESS(statsService.findRoomUsage(from, to));
    }

    @Operation(summary = "시작 시각별 예약 건수 (ADMIN)", description = "예: /stats/hours?from=2026-12-01&to=2026-12-03 · 건수가 많은 시각부터")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "data: [{ hour, count }]"),
            @ApiResponse(responseCode = "400", description = "INVALID_PERIOD · 날짜 모양 틀림"),
            @ApiResponse(responseCode = "403", description = "ADMIN 아님")
    })
    @GetMapping("/hours")
    public ResponseEntity<?> findBusyHours(
            @Parameter(example = "2026-12-01") @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(example = "2026-12-03") @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseUtil.SUCCESS(statsService.findBusyHours(from, to));
    }
}
