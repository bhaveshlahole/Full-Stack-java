export default function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) return null;

  const pages = [];
  for (let i = 0; i < totalPages; i++) {
    if (i === 0 || i === totalPages - 1 || Math.abs(i - page) <= 1) {
      pages.push(i);
    } else if (pages[pages.length - 1] !== '...') {
      pages.push('...');
    }
  }

  return (
    <div className="pagination">
      <button className="btn btn-gray" disabled={page === 0} onClick={() => onPageChange(page - 1)}>
        &larr; Prev
      </button>
      {pages.map((p, idx) =>
        p === '...' ? (
          <span key={`e-${idx}`} className="page-dots">...</span>
        ) : (
          <button
            key={p}
            className={`btn ${p === page ? 'btn-orange' : 'btn-gray'}`}
            onClick={() => onPageChange(p)}
          >
            {p + 1}
          </button>
        )
      )}
      <button
        className="btn btn-gray"
        disabled={page >= totalPages - 1}
        onClick={() => onPageChange(page + 1)}
      >
        Next &rarr;
      </button>
    </div>
  );
}