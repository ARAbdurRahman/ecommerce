import { Link } from 'react-router-dom'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'

const money = value => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(Number(value || 0))
export default function ProductCard({ product }) {
  const { addToCart } = useCart()
  const { isAuthenticated } = useAuth()
  const id = product.id
  const price = product.discountPrice ?? product.price
  const image = product.imageUrl || product.image || 'https://placehold.co/600x420?text=Product'
  const add = async () => {
    if (!isAuthenticated) { alert('Please login to add products to your cart.'); return }
    try { await addToCart(id, 1); alert('Product added to cart') }
    catch (e) { alert(e.response?.data?.message || 'Unable to add product') }
  }
  return <div className="card product-card h-100">
    <Link to={`/products/${id}`}><img src={image} className="card-img-top product-image" alt={product.name} onError={e => { e.currentTarget.src = 'https://placehold.co/600x420?text=Product' }}/></Link>
    <div className="card-body d-flex flex-column">
      <div className="text-muted small">{product.brand || product.category?.name || 'Featured product'}</div>
      <Link to={`/products/${id}`} className="product-title">{product.name}</Link>
      <div className="mt-auto pt-3 d-flex align-items-center justify-content-between">
        <strong className="text-primary">{money(price)}</strong>
        <button className="btn btn-primary btn-sm" onClick={add}><i className="bi bi-cart-plus me-1"/>Add</button>
      </div>
    </div>
  </div>
}