import { useEffect, useState } from 'react'
import ProductCard from '../components/ProductCard'
import Loading from '../components/Loading'
import { productService } from '../services/productService'
import { categoryService } from '../services/categoryService'

export default function Products() {
  const [products, setProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [keyword, setKeyword] = useState('')
  const [categoryId, setCategoryId] = useState('')
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(1)
  const [loading, setLoading] = useState(true)
  const load = async (pageNo = page) => {
    setLoading(true)
    try {
      const result = await productService.search({ keyword, categoryId: categoryId || undefined, minPrice: minPrice || undefined, maxPrice: maxPrice || undefined, page: pageNo, size: 12, sortBy: 'createdAt', direction: 'desc' })
      setProducts(result.content || result.data?.content || result || [])
      setTotalPages(result.totalPages || 1)
      setPage(pageNo)
    } catch (e) { console.error(e); setProducts([]) }
    finally { setLoading(false) }
  }
  useEffect(() => { categoryService.list().then(r => setCategories(r || [])).catch(console.error); load(0) }, [])
  const submit = e => { e.preventDefault(); load(0) }
  return <main className="container py-5">
    <div className="mb-4"><span className="section-kicker">OUR COLLECTION</span><h1 className="fw-bold">All Products</h1></div>
    <form className="filter-panel row g-3 mb-4" onSubmit={submit}>
      <div className="col-md-4"><label className="form-label">Search</label><input className="form-control" value={keyword} onChange={e => setKeyword(e.target.value)} placeholder="Product name, brand..."/></div>
      <div className="col-md-3"><label className="form-label">Category</label><select className="form-select" value={categoryId} onChange={e => setCategoryId(e.target.value)}><option value="">All categories</option>{categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}</select></div>
      <div className="col-md-2"><label className="form-label">Min price</label><input type="number" min="0" className="form-control" value={minPrice} onChange={e => setMinPrice(e.target.value)}/></div>
      <div className="col-md-2"><label className="form-label">Max price</label><input type="number" min="0" className="form-control" value={maxPrice} onChange={e => setMaxPrice(e.target.value)}/></div>
      <div className="col-md-1 d-flex align-items-end"><button className="btn btn-primary w-100"><i className="bi bi-search"/></button></div>
    </form>
    {loading ? <Loading/> : products.length ? <><div className="row g-4">{products.map(p => <div className="col-12 col-sm-6 col-lg-3" key={p.id}><ProductCard product={p}/></div>)}</div>
      <div className="d-flex justify-content-center gap-3 mt-4"><button className="btn btn-outline-primary" disabled={page <= 0} onClick={() => load(page - 1)}>Previous</button><span className="align-self-center">Page {page + 1} of {totalPages}</span><button className="btn btn-outline-primary" disabled={page + 1 >= totalPages} onClick={() => load(page + 1)}>Next</button></div></>
      : <div className="empty-state">No products found. Try changing your filters.</div>}
  </main>
}