package kr.ac.kopo.studyroom.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.ac.kopo.studyroom.service.FacilityService;
import kr.ac.kopo.studyroom.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "시설 (Facility)", description = "검색 화면의 시설 체크 상자에 쓰는 목록")
@RestController
@RequiredArgsConstructor
@RequestMapping("/facilities")
public class FacilityController {

    private final FacilityService facilityService;

    @Operation(summary = "시설 전체 목록")
    @GetMapping("/list")
    public ResponseEntity<?> findAllFacility() {
        return ResponseUtil.SUCCESS(facilityService.findAllFacility());
    }
}
