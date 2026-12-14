package kr.ac.kopo.studyroom.domain;

import jakarta.persistence.*;
import lombok.*;

/** notices 테이블 한 행 = 공지 한 건 */
@Entity
@Table(name = "notices")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Notice extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notice_id")
    private Long noticeId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private Boolean pinned;     // 위에 고정

    @Column(name = "view_count", nullable = false)
    private Integer viewCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "writer_id", nullable = false)
    private Users writer;

    public void updateNotice(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public void updatePinned(boolean pinned) {
        this.pinned = pinned;
    }

    public void increaseViewCount() {
        this.viewCount = this.viewCount + 1;
    }
}
