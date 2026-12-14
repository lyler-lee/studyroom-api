package kr.ac.kopo.studyroom.util;

import kr.ac.kopo.studyroom.dto.SortDataDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Map;

/**
 * page·limit·정렬 요청을 Spring Data 의 Pageable 로 바꾸는 도구.
 * Repository 의 @Query 메서드에 Pageable 을 넘기면 LIMIT/OFFSET 과 ORDER BY 를 붙여 준다.
 *
 * 정렬 칸은 "허락한 이름(sortKeys)"만 받는다. 클라이언트가 보낸 글자를 그대로 ORDER BY 에 넣으면
 * 없는 칸 이름이 왔을 때 SQL 오류(500)가 나기 때문이다.
 */
public final class PagingUtil {

    private static final int MAX_LIMIT = 100;

    private PagingUtil() {
    }

    /**
     * @param page        0부터 시작하는 페이지 번호
     * @param limit       한 페이지 개수 (1~100)
     * @param sortData    {"key":"startAt","value":"desc"} (없어도 됨)
     * @param sortKeys    요청 key → 엔티티 필드 경로 (예: "roomName" → "room.name")
     * @param defaultSort sortData 가 없거나 허락하지 않은 key 일 때 쓰는 정렬
     */
    public static Pageable toPageable(int page, int limit, SortDataDto sortData,
                                      Map<String, String> sortKeys, Sort defaultSort) {
        int safePage = Math.max(page, 0);
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);
        return PageRequest.of(safePage, safeLimit,
                toSort(sortData, sortKeys, defaultSort));
    }

    private static Sort toSort(SortDataDto sortData, Map<String, String> sortKeys, Sort defaultSort) {
        if (sortData == null || sortData.key() == null
                || !sortKeys.containsKey(sortData.key())) {
            return defaultSort;                 // 허락하지 않은 칸 → 기본 정렬
        }
        Sort.Direction direction = "asc".equalsIgnoreCase(sortData.value())
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, sortKeys.get(sortData.key()));
    }
}
