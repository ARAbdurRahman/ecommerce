import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import ProductCard from '../components/ProductCard'
import Loading from '../components/Loading'
import { productService } from '../services/productService'

export default function Home() {
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  useEffect(() => { productService.list({ page: 0, size: 8 }).then(r => setProducts(r.content || r || [])).catch(console.error).finally(() => setLoading(false)) }, [])
  return <>
    <section className="hero"><div className="container py-5"><div className="row align-items-center"><div className="col-lg-7">
      <span className="hero-kicker">WELCOME TO ELEVATE STORE</span><h1 className="display-4 fw-bold mt-3">Shopping made <span>simple.</span></h1>
      <p className="lead text-white-50">Discover quality products, great value and a smooth checkout experience.</p>
      <Link className="btn btn-warning btn-lg mt-2" to="/products">Explore Products <i className="bi bi-arrow-right ms-2"/></Link>
    </div><div className="col-lg-5 text-center d-none d-lg-block"><i className="bi bi-bag-check hero-icon"/></div></div></div></section>
    <section className="container py-5"><div className="d-flex justify-content-between align-items-center mb-4"><div><span className="section-kicker">HANDPICKED FOR YOU</span><h2 className="fw-bold">Featured Products</h2></div><Link to="/products">View all <i className="bi bi-arrow-right"/></Link></div>
      {loading ? <Loading/> : <div className="row g-4">{products.slice(0, 8).map(p => <div className="col-12 col-sm-6 col-lg-3" key={p.id}><ProductCard product={p}/></div>)}</div>}
    </section>
  </>
}