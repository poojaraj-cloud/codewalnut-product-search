export async function searchProducts({ q, category, page, size }, { signal } = {}) {
  const params = new URLSearchParams({
    q,
    category,
    page: String(page),
    size: String(size),
  })

  let response
  try {
    response = await fetch(`/api/products/search?${params.toString()}`, { signal })
  } catch (error) {
    if (error.name === 'AbortError') {
      throw error
    }
    throw new Error('The product service is unavailable. Check your connection and try again.')
  }

  let body
  try {
    body = await response.json()
  } catch {
    body = null
  }

  if (!response.ok) {
    const message = body?.message
      || (response.status === 400
        ? 'The search parameters are invalid. Update your filters and try again.'
        : `Unable to load products (HTTP ${response.status}). Please try again.`)
    throw new Error(message)
  }

  if (!body || !Array.isArray(body.items)) {
    throw new Error('The product service returned an unexpected response. Please retry.')
  }

  return body
}
