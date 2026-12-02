import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { addressService } from '../services/addressService'
import { orderService } from '../services/orderService'
import { paymentService } from '../services/paymentService'
import { useCart } from '../context/CartContext'
import { errorMessage } from '../services/api'

const money = n => new Intl.NumberFormat('en-IN', { style:'currency', currency:'INR' }).format(Number(n || 0))
export default function Checkout() {
  const [addresses, setAddresses] = useState([])
  const [addressId, setAddressId] = useState('')
  const [newAddress, setNewAddress] = useState({ fullName:'', phone:'', addressLine1:'', addressLine2:'', city:'', state:'', postalCode:'', country:'India' })
  const [adding, setAdding] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const { total, items, refreshCart } = useCart()
  const navigate = useNavigate()
  useEffect(() => { addressService.list().then(r => { const list = r || []; setAddresses(list); if (list[0]) setAddressId(String(list[0].id)) }).catch(() => {}) }, [])
  const saveAddress = async () => {
    try { const saved = await addressService.create(newAddress); const list = await addressService.list(); setAddresses(list || []); setAddressId(String(saved.id || list?.[0]?.id || '')); setAdding(false) }
    catch (e) { setError(errorMessage(e)) }
  }
  const pay = async () => {
    setBusy(true); setError('')
    try {
      if (!addressId) throw new Error('Please select or add a delivery address.')
      const order = await orderService.checkout(Number(addressId))
      const orderId = order.id || order.orderId
      const payment = await paymentService.create(orderId)
      const key = payment.keyId || payment.razorpayKeyId || import.meta.env.VITE_RAZORPAY_KEY_ID
      if (!window.Razorpay) throw new Error('Razorpay checkout script is not loaded.')
      if (!key) throw new Error('Razorpay Key ID is missing. Configure it in the backend response or VITE_RAZORPAY_KEY_ID.')
      const options = {
        key,
        amount: payment.amount,
        currency: payment.currency || 'INR',
        name: 'Elevate Store',
        description: `Order ${order.orderNumber || orderId}`,
        order_id: payment.razorpayOrderId || payment.orderId,
        handler: async response => {
          try {
            await paymentService.verify({
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature
            })
            await refreshCart()
            navigate('/payment-result', { state: { success:true, orderId } })
          } catch (e) { navigate('/payment-result', { state: { success:false, message:errorMessage(e), orderId } }) }
        },
        prefill: { name: newAddress.fullName, contact: newAddress.phone },
        theme: { color: '#1d4ed8' },
        modal: { ondismiss: () => setBusy(false) }
      }
      const checkout = new window.Razorpay(options)
      checkout.on('payment.failed', response => { setError(response.error?.description || 'Payment failed.'); setBusy(false) })
      checkout.open()
    } catch (e) { setError(errorMessage(e)); setBusy(false) }
  }
  if (!items.length) return <div className="container py-5">Your cart is empty.</div>
  return <main className="container py-5"><h1 className="fw-bold mb-4">Checkout</h1><div className="row g-4">
    <div className="col-lg-7"><div className="summary-card"><h5 className="mb-3">Delivery Address</h5>
      {addresses.map(a => <label className="address-option" key={a.id}><input type="radio" name="address" checked={addressId===String(a.id)} onChange={() => setAddressId(String(a.id))}/><span><strong>{a.fullName || a.name}</strong><br/>{a.addressLine1}, {a.city}, {a.state} - {a.postalCode}<br/>{a.phone}</span></label>)}
      <button className="btn btn-outline-primary btn-sm mt-2" onClick={() => setAdding(!adding)}>+ Add new address</button>
      {adding && <div className="row g-2 mt-2">{Object.entries(newAddress).map(([key,value]) => <div className="col-md-6" key={key}><input className="form-control" placeholder={key.replace(/([A-Z])/g,' $1')} value={value} onChange={e => setNewAddress({...newAddress,[key]:e.target.value})}/></div>)}<div><button className="btn btn-primary btn-sm mt-2" onClick={saveAddress}>Save address</button></div></div>}
    </div></div>
    <div className="col-lg-5"><div className="summary-card"><h5>Payment Summary</h5>{items.map(i => <div className="d-flex justify-content-between py-2" key={i.id}><span>{i.product?.name || i.productName || 'Product'} × {i.quantity}</span><span>{money(Number(i.unitPrice ?? i.price ?? i.product?.price ?? 0)*i.quantity)}</span></div>)}<hr/><div className="d-flex justify-content-between"><strong>Total</strong><h4 className="text-primary">{money(total)}</h4></div>
      {error && <div className="alert alert-danger mt-3">{error}</div>}<button className="btn btn-primary w-100 mt-3" onClick={pay} disabled={busy}>{busy ? 'Processing...' : 'Pay with Razorpay'}</button><small className="text-muted d-block mt-2">Payment is processed by Razorpay. Use test mode credentials during development.</small>
    </div></div></div></main>
}