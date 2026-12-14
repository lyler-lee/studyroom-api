package kr.ac.kopo.studyroom.repository;

import kr.ac.kopo.studyroom.domain.Notice;
import kr.ac.kopo.studyroom.dto.notice.FindAllNoticeResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    /** 공지 목록 (제목·내용 검색 + 페이지). keyword 가 빈 글자("")면 LIKE '%%' 라서 전체가 나온다 */
    @Query(value = """
            SELECT new kr.ac.kopo.studyroom.dto.notice.FindAllNoticeResponseDto(
                       n.noticeId, n.title, n.pinned, n.viewCount, w.name, n.createdAt)
            FROM Notice n
            JOIN n.writer w
            WHERE n.title LIKE CONCAT('%', :keyword, '%')
               OR n.content LIKE CONCAT('%', :keyword, '%')
            """,
            countQuery = """
            SELECT COUNT(n)
            FROM Notice n
            WHERE n.title LIKE CONCAT('%', :keyword, '%')
               OR n.content LIKE CONCAT('%', :keyword, '%')
            """)
    Page<FindAllNoticeResponseDto> findAllByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
