import { Routes, Route } from 'react-router-dom'
import Navbar from './components/Navbar'
import Footer from './components/Footer'
import ProtectedRoute from './components/ProtectedRoute'
import AdminRoute from './components/AdminRoute'
import Home from './pages/Home'
import Products from './pages/Products'
import ProductDetails from './pages/ProductDetails'
import Login from './pages/Login'
import Register from './pages/Register'
import Cart from './pages/Cart'
import Checkout from './pages/Checkout'
import PaymentResult from './pages/PaymentResult'
import MyOrders from './pages/MyOrders'
import OrderDetails from './pages/OrderDetails'
import AdminDashboard from './pages/AdminDashboard'
import AdminProducts from './pages/AdminProducts'
import AdminOrders from './pages/AdminOrders'

export default function App() {
  return <div className="app-shell"><Navbar/><Routes>
    <Route path="/" element={<Home/>}/><Route path="/products" element={<Products/>}/><Route path="/products/:id" element={<ProductDetails/>}/>
    <Route path="/login" element={<Login/>}/><Route path="/register" element={<Register/>}/>
    <Route element={<ProtectedRoute/>}><Route path="/cart" element={<Cart/>}/><Route path="/checkout" element={<Checkout/>}/><Route path="/payment-result" element={<PaymentResult/>}/><Route path="/orders" element={<MyOrders/>}/><Route path="/orders/:id" element={<OrderDetails/>}/></Route>
    <Route element={<AdminRoute/>}><Route path="/admin" element={<AdminDashboard/>}/><Route path="/admin/products" element={<AdminProducts/>}/><Route path="/admin/orders" element={<AdminOrders/>}/></Route>
    <Route path="*" element={<main className="container py-5 text-center"><h1>404</h1><p>Page not found.</p><a href="/">Go Home</a></main>}/>
  </Routes><Footer/></div>
}