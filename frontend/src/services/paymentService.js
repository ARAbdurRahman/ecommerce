
import api, { payload } from './api'

export const paymentService = {

  async createPayment(orderId) {
    const response = await api.post('/payments/create', {
      orderId
    })

    return payload(response)
  },

  async verifyPayment(paymentReference, simulateSuccess) {
    const response = await api.post('/payments/verify', {
      paymentReference,
      simulateSuccess
    })

    return payload(response)
  }
}
