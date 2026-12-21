const usdFormatter = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
})

function ProductTable({ products }) {
  if (products.length === 0) {
    return (
      <div className="empty-state" role="status">
        <div className="empty-icon" aria-hidden="true">
          <svg viewBox="0 0 48 48">
            <circle cx="21" cy="21" r="12" />
            <path d="m30 30 9 9M16 21h10" />
          </svg>
        </div>
        <h3>No products found</h3>
        <p>Try another name or clear a filter to see more products.</p>
      </div>
    )
  }

  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            <th scope="col">Product ID</th>
            <th scope="col">Product Name</th>
            <th scope="col">Category</th>
            <th scope="col" className="price-column">Price</th>
          </tr>
        </thead>
        <tbody>
          {products.map((product) => (
            <tr key={product.id}>
              <td><span className="product-id">{product.id}</span></td>
              <td className="product-name">{product.name}</td>
              <td>
                <span className={`category-badge category-${product.category?.toLowerCase()}`}>
                  {product.category}
                </span>
              </td>
              <td className="price-column price-value">
                {usdFormatter.format(product.priceCents / 100)}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default ProductTable
