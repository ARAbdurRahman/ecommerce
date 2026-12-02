import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { orderService } from '../services/orderService'
const money = n => new Intl.NumberFormat('en-IN', { style:'currency', currency:'INR' }).format(Number(n || 0))
export default function OrderDetails() {
  const { id } = useParams()
  const [order,setOrder] = useState(null)
  useEffect(() => { orderService.get(id).then(setOrder).catch(console.error) }, [id])
  if (!order) return <div className="container py-5">Loading order...</div>
  const lines = order.items || order.orderItems || []
  return <main className="container py-5"><Link to="/orders">← My Orders</Link><h1 className="fw-bold mt-3">Order {order.orderNumber || `#${order.id}`}</h1><p>Status: <span className="badge bg-info text-dark">{order.status}</span></p>
    <div className="summary-card mt-4">{lines.map(line => <div className="d-flex justify-content-between py-2" key={line.id}><span>{line.productName || line.product?.name} × {line.quantity}</span><strong>{money(line.subtotal ?? line.price*line.quantity)}</strong></div>)}<hr/><div className="d-flex justify-content-between"><strong>Total</strong><h4>{money(order.totalAmount)}</h4></div></div>
  </main>
}