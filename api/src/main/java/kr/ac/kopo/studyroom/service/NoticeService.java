package kr.ac.kopo.studyroom.service;

import kr.ac.kopo.studyroom.domain.Notice;
import kr.ac.kopo.studyroom.domain.Users;
import kr.ac.kopo.studyroom.dto.PagingResponseDto;
import kr.ac.kopo.studyroom.dto.SortDataDto;
import kr.ac.kopo.studyroom.dto.notice.*;
import kr.ac.kopo.studyroom.error.ErrorCode;
import kr.ac.kopo.studyroom.error.exception.NoticeException;
import kr.ac.kopo.studyroom.error.exception.UserException;
import kr.ac.kopo.studyroom.jwt.JwtPrincipal;
import kr.ac.kopo.studyroom.repository.NoticeRepository;
import kr.ac.kopo.studyroom.repository.UsersRepository;
import kr.ac.kopo.studyroom.util.PagingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoticeService {

    private static final Map<String, String> SORT_KEYS = Map.of(
            "createdAt", "createdAt",
            "viewCount", "viewCount",
            "title", "title");
    /** 고정 공지 먼저, 그다음 최신 순 */
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.desc("pinned"), Sort.Order.desc("createdAt"), Sort.Order.desc("noticeId"));

    private final NoticeRepository noticeRepository;
    private final UsersRepository usersRepository;

    public PagingResponseDto<List<FindAllNoticeResponseDto>> findAll(NoticeSearchConditionDto condition,
                                                                    SortDataDto sortData, int page, int limit) {
        Pageable pageable = PagingUtil.toPageable(page, limit, sortData, SORT_KEYS, DEFAULT_SORT);
        String keyword = (condition == null || condition.keyword() == null) ? "" : condition.keyword().trim();
        Page<FindAllNoticeResponseDto> result = noticeRepository.findAllByKeyword(keyword, pageable);
        return new PagingResponseDto<>(result.getContent(), result.getTotalElements());
    }

    /** 상세를 볼 때마다 조회수 +1 (읽기지만 값을 바꾸므로 readOnly 가 아닌 @Transactional) */
    @Transactional
    public FindOneNoticeResponseDto findOne(Long noticeId) {
        Notice notice = findNotice(noticeId);
        notice.increaseViewCount();
        return new FindOneNoticeResponseDto(notice);
    }

    @Transactional
    public CreateNoticeResponseDto save(JwtPrincipal loginUser, CreateNoticeRequestDto request) {
        Users writer = usersRepository.findById(loginUser.getUserId())
                .orElseThrow(() -> new UserException(ErrorCode.NOT_FOUND_USER));
        Notice notice = Notice.builder()
                .title(request.title())
                .content(request.content())
                .pinned(Boolean.TRUE.equals(request.pinned()))
                .viewCount(0)
                .writer(writer)
                .build();
        noticeRepository.save(notice);
        return new CreateNoticeResponseDto(notice.getNoticeId());
    }

    @Transactional
    public void updateNotice(Long noticeId, UpdateNoticeRequestDto request) {
        findNotice(noticeId).updateNotice(request.title(), request.content());
    }

    @Transactional
    public void updatePin(Long noticeId, UpdateNoticePinRequestDto request) {
        findNotice(noticeId).updatePinned(request.pinned());
    }

    @Transactional
    public void deleteNotice(Long noticeId) {
        noticeRepository.delete(findNotice(noticeId));
    }

    private Notice findNotice(Long noticeId) {
        return noticeRepository.findById(noticeId)
                .orElseThrow(() -> new NoticeException(ErrorCode.NOT_FOUND_NOTICE));
    }
}
