import { useEffect, useState } from 'react'
import { searchProducts } from './services/productApi.js'
import CategoryFilter from './components/CategoryFilter.jsx'
import ErrorState from './components/ErrorState.jsx'
import LoadingState from './components/LoadingState.jsx'
import Pagination from './components/Pagination.jsx'
import ProductTable from './components/ProductTable.jsx'
import SearchBar from './components/SearchBar.jsx'
import './App.css'

function App() {
  const [query, setQuery] = useState('')
  const [category, setCategory] = useState('')
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(20)
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [retryKey, setRetryKey] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    let requestIsCurrent = true

    const timer = window.setTimeout(async () => {
      setLoading(true)
      setError('')

      try {
        const response = await searchProducts(
          { q: query, category, page, size },
          { signal: controller.signal },
        )

        if (requestIsCurrent) {
          setResult(response)
        }
      } catch (requestError) {
        if (requestIsCurrent && requestError.name !== 'AbortError') {
          setError(requestError.message)
        }
      } finally {
        if (requestIsCurrent) {
          setLoading(false)
        }
      }
    }, 300)

    return () => {
      requestIsCurrent = false
      window.clearTimeout(timer)
      controller.abort()
    }
  }, [query, category, page, size, retryKey])

  function updateQuery(value) {
    setLoading(true)
    setError('')
    setQuery(value)
    setPage(0)
  }

  function updateCategory(value) {
    setLoading(true)
    setError('')
    setCategory(value)
    setPage(0)
  }

  function updatePageSize(value) {
    setLoading(true)
    setError('')
    setSize(value)
    setPage(0)
  }

  function clearFilters() {
    setLoading(true)
    setError('')
    setQuery('')
    setCategory('')
    setPage(0)
  }

  function updatePage(nextPage) {
    setLoading(true)
    setError('')
    setPage(nextPage)
  }

  function retrySearch() {
    setLoading(true)
    setError('')
    setRetryKey((key) => key + 1)
  }

  const total = result?.total ?? 0
  const totalPages = result?.totalPages ?? 0

  return (
    <main className="app-shell">
      <header className="page-header">
        <div className="brand-mark" aria-hidden="true">CW</div>
        <div>
          <p className="eyebrow">CATALOG</p>
          <h1>Product Search</h1>
          <p className="page-subtitle">Search and explore the product catalog.</p>
        </div>
      </header>

      <section className="search-panel" aria-labelledby="search-heading">
        <div className="section-heading">
          <div>
            <p className="eyebrow">FIND WHAT YOU NEED</p>
            <h2 id="search-heading">Search products</h2>
          </div>
          <span className="search-hint">Search by name prefix</span>
        </div>
        <div className="filters-row">
          <SearchBar value={query} onChange={updateQuery} />
          <CategoryFilter value={category} onChange={updateCategory} />
          <button
            className="button button-secondary clear-button"
            type="button"
            onClick={clearFilters}
            disabled={!query && !category}
          >
            Clear filters
          </button>
        </div>
      </section>

      <section className="results-panel" aria-labelledby="results-heading">
        <div className="results-heading">
          <div>
            <h2 id="results-heading">Products</h2>
            <p className="results-count" aria-live="polite">
              {loading && result === null
                ? 'Loading catalog…'
                : `${total.toLocaleString()} ${total === 1 ? 'product' : 'products'} found`}
            </p>
          </div>
          {loading && result !== null && (
            <span className="updating-indicator" role="status">Updating results…</span>
          )}
        </div>

        {error ? (
          <ErrorState message={error} onRetry={retrySearch} />
        ) : loading && result === null ? (
          <LoadingState />
        ) : loading ? (
          <div className="table-loading" role="status" aria-live="polite">
            <span className="spinner" aria-hidden="true" />
            <span>Loading products…</span>
          </div>
        ) : (
          <ProductTable products={result?.items ?? []} />
        )}

        <Pagination
          page={page}
          totalPages={totalPages}
          size={size}
          loading={loading}
          onPageChange={updatePage}
          onSizeChange={updatePageSize}
        />
      </section>

      <footer className="page-footer">
        <span>Product catalog</span>
        <span>Prices shown in USD</span>
      </footer>
    </main>
  )
}

export default App
