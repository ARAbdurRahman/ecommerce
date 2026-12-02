import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { productService } from '../services/productService'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'
import Loading from '../components/Loading'

const money = n => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(Number(n || 0))
export default function ProductDetails() {
  const { id } = useParams()
  const [product, setProduct] = useState(null)
  const [loading, setLoading] = useState(true)
  const [quantity, setQuantity] = useState(1)
  const { addToCart } = useCart()
  const { isAuthenticated } = useAuth()
  useEffect(() => { productService.get(id).then(setProduct).catch(console.error).finally(() => setLoading(false)) }, [id])
  if (loading) return <Loading/>
  if (!product) return <main className="container py-5">Product not found. <Link to="/products">Back to products</Link></main>
  const add = async () => {
    if (!isAuthenticated) return alert('Please login first.')
    try { await addToCart(product.id, quantity); alert('Added to cart') } catch (e) { alert(e.response?.data?.message || 'Could not add item') }
  }
  return <main className="container py-5"><Link to="/products" className="text-decoration-none"><i className="bi bi-arrow-left"/> Back to products</Link>
    <div className="row g-5 mt-2"><div className="col-md-6"><img className="details-image" src={product.imageUrl || product.image || 'https://placehold.co/800x650?text=Product'} alt={product.name}/></div>
    <div className="col-md-6"><span className="section-kicker">{product.brand || product.category?.name || 'PRODUCT'}</span><h1 className="fw-bold mt-2">{product.name}</h1><h3 className="text-primary my-3">{money(product.discountPrice ?? product.price)}</h3>
      <p className="text-muted">{product.description || 'No description available.'}</p><p>Availability: <strong>{Number(product.stockQuantity) > 0 ? `${product.stockQuantity} in stock` : 'Out of stock'}</strong></p>
      <div className="d-flex gap-2 align-items-center my-4"><label htmlFor="qty">Quantity</label><input id="qty" type="number" min="1" max={product.stockQuantity || 99} className="form-control quantity-input" value={quantity} onChange={e => setQuantity(Math.max(1, Number(e.target.value)))}/></div>
      <button className="btn btn-primary btn-lg" disabled={Number(product.stockQuantity) <= 0} onClick={add}><i className="bi bi-cart-plus me-2"/>Add to Cart</button>
    </div></div></main>
}