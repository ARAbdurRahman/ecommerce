import { useEffect, useState } from 'react'
import { orderService } from '../services/orderService'
const statuses = ['PENDING','CONFIRMED','PROCESSING','SHIPPED','DELIVERED','CANCELLED']
export default function AdminOrders() {
  const [orders,setOrders] = useState([])
  const [error,setError] = useState('')
  const load = () => orderService.all().then(r=>setOrders(r || [])).catch(e=>setError(e.response?.data?.message || 'Unable to load orders'))
  useEffect(()=>{load()},[])
  const update = async (id,status) => { try { await orderService.updateStatus(id,status); await load() } catch(e) { setError(e.response?.data?.message || 'Status update failed') } }
  return <main className="container py-5"><h1 className="fw-bold mb-4">Manage Orders</h1>{error && <div className="alert alert-danger">{error}</div>}
    <div className="table-responsive"><table className="table align-middle"><thead><tr><th>Order</th><th>Customer</th><th>Total</th><th>Status</th><th>Update</th></tr></thead><tbody>{orders.map(o=><tr key={o.id}><td>{o.orderNumber || o.id}</td><td>{o.user?.name || o.customerName || o.user?.email || '—'}</td><td>₹{o.totalAmount}</td><td>{o.status}</td><td><select className="form-select form-select-sm" value={o.status} onChange={e=>update(o.id,e.target.value)}>{statuses.map(s=><option key={s}>{s}</option>)}</select></td></tr>)}</tbody></table></div>
  </main>
}