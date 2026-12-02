import { Link, useLocation } from 'react-router-dom'
export default function PaymentResult() {
  const { state } = useLocation()
  const success = state?.success
  return <main className="container py-5 text-center"><i className={`bi ${success ? 'bi-check-circle-fill text-success' : 'bi-exclamation-circle-fill text-danger'} display-1`}/><h1 className="fw-bold mt-3">{success ? 'Payment successful' : 'Payment not confirmed'}</h1><p className="text-muted">{success ? `Your order ${state?.orderId || ''} has been submitted.` : (state?.message || 'Please check your order status before retrying payment.')}</p><Link to="/orders" className="btn btn-primary me-2">View Orders</Link><Link to="/products" className="btn btn-outline-primary">Continue Shopping</Link></main>
}