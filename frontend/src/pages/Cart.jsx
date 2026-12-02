import { Link, useNavigate } from 'react-router-dom'
import { useCart } from '../context/CartContext'

const money = n => new Intl.NumberFormat('en-IN', { style:'currency', currency:'INR' }).format(Number(n || 0))
export default function Cart() {
  const { items, total, updateQuantity, removeItem, loading } = useCart()
  const navigate = useNavigate()
  const productOf = item => item.product || item
  const unit = item => Number(item.unitPrice ?? item.price ?? item.product?.discountPrice ?? item.product?.price ?? 0)
  if (loading) return <div className="container py-5">Loading cart...</div>
  return <main className="container py-5"><h1 className="fw-bold mb-4">Shopping Cart</h1>
    {!items.length ? <div className="empty-state"><i className="bi bi-cart-x display-4"/><h4 className="mt-3">Your cart is empty</h4><Link className="btn btn-primary mt-2" to="/products">Start Shopping</Link></div> :
    <div className="row g-4"><div className="col-lg-8">{items.map(item => { const p = productOf(item); return <div className="cart-row" key={item.id}>
      <img src={p.imageUrl || p.image || 'https://placehold.co/120x100?text=Item'} alt={p.name}/>
      <div className="flex-grow-1"><Link className="fw-semibold text-decoration-none" to={`/products/${p.id}`}>{p.name || item.productName}</Link><div className="text-muted small">{money(unit(item))} each</div>
      <div className="d-flex gap-2 align-items-center mt-2"><button className="btn btn-sm btn-outline-secondary" onClick={() => updateQuantity(item.id, Number(item.quantity)-1)} disabled={Number(item.quantity)<=1}>−</button><span>{item.quantity}</span><button className="btn btn-sm btn-outline-secondary" onClick={() => updateQuantity(item.id, Number(item.quantity)+1)}>+</button><button className="btn btn-sm btn-link text-danger" onClick={() => removeItem(item.id)}>Remove</button></div></div>
      <strong>{money(unit(item)*Number(item.quantity))}</strong>
    </div>})}</div>
    <div className="col-lg-4"><div className="summary-card"><h5>Order Summary</h5><div className="d-flex justify-content-between my-3"><span>Subtotal</span><strong>{money(total)}</strong></div><div className="d-flex justify-content-between border-top pt-3"><span>Total</span><h4 className="text-primary">{money(total)}</h4></div><button className="btn btn-primary w-100 mt-3" onClick={() => navigate('/checkout')}>Proceed to Checkout</button></div></div></div>}
  </main>
}