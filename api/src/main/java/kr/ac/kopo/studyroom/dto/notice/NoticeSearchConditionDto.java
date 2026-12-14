package kr.ac.kopo.studyroom.dto.notice;

/** 공지 검색 조건: 제목·내용에 keyword 가 들어간 것 (없으면 전체) */
public record NoticeSearchConditionDto(String keyword) {
}
