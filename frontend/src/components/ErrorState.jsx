function ErrorState({ message, onRetry }) {
  return (
    <div className="error-state" role="alert">
      <div className="error-mark" aria-hidden="true">!</div>
      <div className="error-content">
        <h3>We couldn’t load the products</h3>
        <p>{message}</p>
        <button className="button button-primary" type="button" onClick={onRetry}>
          Retry
        </button>
      </div>
    </div>
  )
}

export default ErrorState
