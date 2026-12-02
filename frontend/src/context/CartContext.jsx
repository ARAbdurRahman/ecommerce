import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { cartService } from '../services/cartService'
import { useAuth } from './AuthContext'

const CartContext = createContext(null)
const getItems = cart => cart?.items || cart?.cartItems || []

export function CartProvider({ children }) {
  const { isAuthenticated } = useAuth()
  const [cart, setCart] = useState({ items: [] })
  const [loading, setLoading] = useState(false)

  const refreshCart = async () => {
    if (!isAuthenticated) { setCart({ items: [] }); return }
    setLoading(true)
    try { setCart(await cartService.get() || { items: [] }) }
    catch (e) { console.error('Could not load cart', e) }
    finally { setLoading(false) }
  }

  useEffect(() => { refreshCart() }, [isAuthenticated])

  const addToCart = async (productId, quantity = 1) => {
    await cartService.add(productId, quantity)
    await refreshCart()
  }
  const updateQuantity = async (itemId, quantity) => {
    if (quantity < 1) return
    await cartService.update(itemId, quantity)
    await refreshCart()
  }
  const removeItem = async itemId => {
    await cartService.remove(itemId)
    await refreshCart()
  }

  const items = getItems(cart)
  const count = items.reduce((sum, item) => sum + Number(item.quantity || 0), 0)
  const total = items.reduce((sum, item) => sum + Number(item.unitPrice ?? item.price ?? item.product?.price ?? 0) * Number(item.quantity || 0), 0)
  const value = useMemo(() => ({ cart, items, count, total, loading, refreshCart, addToCart, updateQuantity, removeItem }), [cart, count, total, loading])
  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}
export const useCart = () => useContext(CartContext)