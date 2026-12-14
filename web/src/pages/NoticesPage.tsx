import { useState } from 'react';
import { api } from '../api';
import { ErrorBox } from '../components/ErrorBox';
import { Pager } from '../components/Pager';
import { dateOf } from '../format';
import { useLoad } from '../useLoad';

const LIMIT = 10;

// 공지 목록과 상세. 제목을 누르면 그 공지를 서버에서 다시 받아 옵니다 (볼 때마다 조회수가 1 올라갑니다).
export function NoticesPage() {
  const [page, setPage] = useState(0);
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const list = useLoad(() => api.notices(page, LIMIT), [page]);

  return (
    <div className="page">
      <h1>공지</h1>
      <div className="split">
        <section className="panel split-list" aria-label="공지 목록">
          <div className="section-head">
            <h2>목록</h2>
            {list.loading && <span className="muted">불러오는 중</span>}
          </div>
          <ErrorBox error={list.error} />
          {list.data && list.data.result.length === 0 && <p className="empty">등록된 공지가 없습니다.</p>}
          {list.data && list.data.result.length > 0 && (
            <ul className="notice-list">
              {list.data.result.map((notice) => (
                <li key={notice.noticeId}>
                  <button
                    type="button"
                    className={`notice-item ${selectedId === notice.noticeId ? 'is-selected' : ''}`}
                    onClick={() => setSelectedId(notice.noticeId)}
                  >
                    <span className="notice-title">
                      {notice.pinned && <span className="chip chip-strong">고정</span>}
                      {notice.title}
                    </span>
                    <span className="muted small">
                      {notice.writerName}, {dateOf(notice.createdAt)}, 조회 {notice.viewCount}
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          )}
          {list.data && <Pager page={page} limit={LIMIT} total={list.data.total} onChange={setPage} />}
        </section>

        <section className="split-detail" aria-label="공지 내용">
          {selectedId === null ? (
            <div className="panel placeholder">
              <h2>내용</h2>
              <p className="muted">목록에서 공지를 고르면 내용이 여기에 나옵니다.</p>
            </div>
          ) : (
            <NoticeDetailView key={selectedId} noticeId={selectedId} />
          )}
        </section>
      </div>
    </div>
  );
}

function NoticeDetailView({ noticeId }: { noticeId: number }) {
  const detail = useLoad(() => api.notice(noticeId), [noticeId]);
  return (
    <article className="panel">
      {detail.loading && <p className="muted">불러오는 중</p>}
      <ErrorBox error={detail.error} />
      {detail.data && (
        <>
          <h2>{detail.data.title}</h2>
          <p className="muted small">
            {detail.data.writerName}, {detail.data.createdAt.slice(0, 16)}, 조회 {detail.data.viewCount}
          </p>
          <p className="notice-content">{detail.data.content}</p>
        </>
      )}
    </article>
  );
}
