function SearchBar({ value, onChange }) {
  return (
    <div className="field search-field">
      <label htmlFor="product-query">Product name</label>
      <div className="input-wrap">
        <svg className="search-icon" viewBox="0 0 24 24" aria-hidden="true">
          <circle cx="10.8" cy="10.8" r="6.8" />
          <path d="m16 16 4.2 4.2" />
        </svg>
        <input
          id="product-query"
          type="search"
          value={value}
          onChange={(event) => onChange(event.target.value)}
          placeholder="Search products by name..."
          autoComplete="off"
        />
      </div>
    </div>
  )
}

export default SearchBar
