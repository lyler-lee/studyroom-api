package kr.ac.kopo.studyroom.dto.notice;

import kr.ac.kopo.studyroom.domain.Notice;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class FindOneNoticeResponseDto {
    private final Long noticeId;
    private final String title;
    private final String content;
    private final Boolean pinned;
    private final Integer viewCount;
    private final String writerName;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public FindOneNoticeResponseDto(Notice n) {
        this.noticeId = n.getNoticeId();
        this.title = n.getTitle();
        this.content = n.getContent();
        this.pinned = n.getPinned();
        this.viewCount = n.getViewCount();
        this.writerName = n.getWriter().getName();
        this.createdAt = n.getCreatedAt();
        this.updatedAt = n.getUpdatedAt();
    }
}
