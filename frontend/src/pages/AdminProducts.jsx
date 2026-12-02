import { useEffect, useState } from 'react'
import { productService } from '../services/productService'
import { categoryService } from '../services/categoryService'
const blank = { name:'', sku:'', description:'', price:'', discountPrice:'', stockQuantity:'', brand:'', categoryId:'', imageUrl:'' }
export default function AdminProducts() {
  const [products,setProducts] = useState([])
  const [categories,setCategories] = useState([])
  const [form,setForm] = useState(blank)
  const [editing,setEditing] = useState(null)
  const [error,setError] = useState('')
  const load = async () => { try { const [p,c] = await Promise.all([productService.list({page:0,size:100}),categoryService.list()]); setProducts(p.content || p || []); setCategories(c || []) } catch(e) { setError(e.response?.data?.message || 'Unable to load admin data') } }
  useEffect(() => { load() }, [])
  const change = e => setForm({...form,[e.target.name]:e.target.value})
  const edit = p => { setEditing(p.id); setForm({...blank,...p,categoryId:p.category?.id || p.categoryId || ''}) }
  const reset = () => { setEditing(null); setForm(blank) }
  const submit = async e => {
    e.preventDefault(); setError('')
    const data = {...form, price:Number(form.price), discountPrice:form.discountPrice ? Number(form.discountPrice) : null, stockQuantity:Number(form.stockQuantity), categoryId:Number(form.categoryId)}
    try { if(editing) await productService.update(editing,data); else await productService.create(data); reset(); await load() }
    catch(err) { setError(err.response?.data?.message || 'Save failed. Check required backend DTO fields.') }
  }
  const remove = async id => { if(!confirm('Delete this product?')) return; try { await productService.remove(id); await load() } catch(e) { setError('Delete failed') } }
  return <main className="container py-5"><h1 className="fw-bold mb-4">Manage Products</h1>{error && <div className="alert alert-danger">{error}</div>}
    <form className="summary-card mb-4" onSubmit={submit}><h5>{editing ? 'Edit Product' : 'Add Product'}</h5><div className="row g-3 mt-1">
      {['name','sku','brand','price','discountPrice','stockQuantity','imageUrl'].map(k => <div className="col-md-4" key={k}><label className="form-label">{k}</label><input className="form-control" name={k} type={['price','discountPrice','stockQuantity'].includes(k)?'number':'text'} value={form[k] ?? ''} onChange={change} required={['name','sku','price','stockQuantity'].includes(k)}/></div>)}
      <div className="col-md-4"><label className="form-label">Category</label><select className="form-select" name="categoryId" value={form.categoryId} onChange={change} required><option value="">Select category</option>{categories.map(c=><option key={c.id} value={c.id}>{c.name}</option>)}</select></div>
      <div className="col-12"><label className="form-label">Description</label><textarea className="form-control" name="description" rows="2" value={form.description} onChange={change}/></div>
      <div className="col-12"><button className="btn btn-primary me-2">{editing?'Update Product':'Create Product'}</button>{editing && <button type="button" className="btn btn-outline-secondary" onClick={reset}>Cancel</button>}</div>
    </div></form>
    <div className="table-responsive"><table className="table align-middle"><thead><tr><th>ID</th><th>Product</th><th>SKU</th><th>Price</th><th>Stock</th><th>Actions</th></tr></thead><tbody>{products.map(p=><tr key={p.id}><td>{p.id}</td><td>{p.name}</td><td>{p.sku}</td><td>₹{p.price}</td><td>{p.stockQuantity}</td><td><button className="btn btn-sm btn-outline-primary me-2" onClick={()=>edit(p)}>Edit</button><button className="btn btn-sm btn-outline-danger" onClick={()=>remove(p.id)}>Delete</button></td></tr>)}</tbody></table></div>
  </main>
}