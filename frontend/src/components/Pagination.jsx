function Pagination({ page, totalPages, size, loading, onPageChange, onSizeChange }) {
  const hasPages = totalPages > 0
  const isFirstPage = page === 0
  const lastReachablePage = Math.min(totalPages - 1, 1000)
  const isLastPage = !hasPages || page >= lastReachablePage
  const pageLimitReached = hasPages && page >= lastReachablePage && page < totalPages - 1

  return (
    <nav className="pagination-bar" aria-label="Product results pages">
      <div className="page-size-control">
        <label htmlFor="page-size">Rows per page</label>
        <select
          id="page-size"
          value={size}
          onChange={(event) => onSizeChange(Number(event.target.value))}
          disabled={loading}
        >
          {[20, 50, 100].map((option) => (
            <option key={option} value={option}>{option}</option>
          ))}
        </select>
      </div>
      <div className="page-controls">
        <span className="page-status" aria-live="polite">
          Page {hasPages ? page + 1 : 0} of {totalPages}
        </span>
        <button
          type="button"
          className="button button-secondary page-button"
          onClick={() => onPageChange((currentPage) => Math.max(0, currentPage - 1))}
          disabled={loading || isFirstPage}
          aria-label="Previous page"
        >
          <span aria-hidden="true">←</span>
          Previous
        </button>
        <button
          type="button"
          className="button button-primary page-button"
          onClick={() => onPageChange((currentPage) => currentPage + 1)}
          disabled={loading || isLastPage}
          aria-label="Next page"
        >
          Next
          <span aria-hidden="true">→</span>
        </button>
        {pageLimitReached && (
          <span className="page-limit-note" role="status">
            Increase rows per page to browse further.
          </span>
        )}
      </div>
    </nav>
  )
}

export default Pagination
