const categories = ['TOOLS', 'OFFICE', 'ELECTRONICS']

function CategoryFilter({ value, onChange }) {
  return (
    <div className="field category-field">
      <label htmlFor="product-category">Category</label>
      <select
        id="product-category"
        value={value}
        onChange={(event) => onChange(event.target.value)}
      >
        <option value="">All Categories</option>
        {categories.map((category) => (
          <option key={category} value={category}>{category}</option>
        ))}
      </select>
    </div>
  )
}

export default CategoryFilter
