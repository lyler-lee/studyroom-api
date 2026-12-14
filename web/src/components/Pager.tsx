type Props = { page: number; limit: number; total: number; onChange: (page: number) => void };

// 페이지 이동. 서버가 준 total(전체 건수)로 전체 쪽수를 계산합니다. page 는 0부터 셉니다.
export function Pager({ page, limit, total, onChange }: Props) {
  const pageCount = Math.max(1, Math.ceil(total / limit));
  return (
    <div className="pager">
      <button type="button" className="btn" disabled={page <= 0} onClick={() => onChange(page - 1)}>
        이전
      </button>
      <span className="pager-text">
        {page + 1} / {pageCount}쪽 (전체 {total}건)
      </span>
      <button type="button" className="btn" disabled={page + 1 >= pageCount} onClick={() => onChange(page + 1)}>
        다음
      </button>
    </div>
  );
}
