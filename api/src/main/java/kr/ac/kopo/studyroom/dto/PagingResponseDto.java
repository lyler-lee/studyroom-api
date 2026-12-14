package kr.ac.kopo.studyroom.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 페이지 목록 응답: result = 이번 페이지 목록, total = 조건에 맞는 전체 건수 (화면의 페이지 번호 계산용) */
@Getter
@AllArgsConstructor
public class PagingResponseDto<T> {
    private T result;
    private long total;
}
