package kr.ac.kopo.studyroom.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kr.ac.kopo.studyroom.dto.FilterDataRequestDto;
import kr.ac.kopo.studyroom.dto.notice.*;
import kr.ac.kopo.studyroom.jwt.JwtPrincipal;
import kr.ac.kopo.studyroom.service.NoticeService;
import kr.ac.kopo.studyroom.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "공지 (Notice)", description = "목록·상세는 로그인한 누구나, 작성·수정·삭제·고정은 ADMIN")
@RestController
@RequiredArgsConstructor
@RequestMapping("/notices")
public class NoticeController {

    private final NoticeService noticeService;

    @Operation(summary = "공지 목록 (검색·페이지)", description = """
            고정 공지가 먼저, 그다음 최신 순입니다.
            본문 예: `{"searchTextData":{"keyword":"휴관"}}` · 정렬 key: createdAt · viewCount · title
            """)
    @PostMapping("/list")
    public ResponseEntity<?> findAllNotice(@Parameter(example = "0") @RequestParam("page") int page,
                                           @Parameter(example = "10") @RequestParam("limit") int limit,
                                           @RequestBody FilterDataRequestDto<NoticeSearchConditionDto> request) {
        return ResponseUtil.SUCCESS(noticeService.findAll(request.getSearchTextData(), request.getSortData(), page, limit));
    }

    @Operation(summary = "공지 상세", description = "볼 때마다 조회수가 1 올라갑니다.")
    @GetMapping("/{noticeId}")
    public ResponseEntity<?> findOne(@PathVariable Long noticeId) {
        return ResponseUtil.SUCCESS(noticeService.findOne(noticeId));
    }

    @Operation(summary = "공지 작성 (ADMIN)")
    @PostMapping("")
    public ResponseEntity<?> addNotice(@AuthenticationPrincipal JwtPrincipal loginUser,
                                       @Valid @RequestBody CreateNoticeRequestDto request) {
        return ResponseUtil.SUCCESS(noticeService.save(loginUser, request));
    }

    @Operation(summary = "공지 수정 (ADMIN)")
    @PutMapping("/{noticeId}")
    public ResponseEntity<?> updateNotice(@PathVariable Long noticeId, @Valid @RequestBody UpdateNoticeRequestDto request) {
        noticeService.updateNotice(noticeId, request);
        return ResponseUtil.SUCCESS();
    }

    @Operation(summary = "공지 고정·해제 (ADMIN)")
    @PutMapping("/{noticeId}/pin")
    public ResponseEntity<?> updatePin(@PathVariable Long noticeId, @Valid @RequestBody UpdateNoticePinRequestDto request) {
        noticeService.updatePin(noticeId, request);
        return ResponseUtil.SUCCESS();
    }

    @Operation(summary = "공지 삭제 (ADMIN)")
    @DeleteMapping("/{noticeId}")
    public ResponseEntity<?> deleteNotice(@PathVariable Long noticeId) {
        noticeService.deleteNotice(noticeId);
        return ResponseUtil.SUCCESS();
    }
}
