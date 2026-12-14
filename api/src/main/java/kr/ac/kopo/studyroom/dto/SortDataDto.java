package kr.ac.kopo.studyroom.dto;

/** 정렬 요청: key = 정렬할 칸 이름, value = asc 또는 desc */
public record SortDataDto(String key, String value) {
}
