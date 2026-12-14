package kr.ac.kopo.studyroom.dto.notice;

import java.time.LocalDateTime;

public record FindAllNoticeResponseDto(
        Long noticeId,
        String title,
        Boolean pinned,
        Integer viewCount,
        String writerName,
        LocalDateTime createdAt
) {}
