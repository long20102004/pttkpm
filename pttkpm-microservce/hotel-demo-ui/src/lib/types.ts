export type Room = {
  id: number
  roomNumber: string
  status: 'AVAILABLE' | 'OCCUPIED' | string
  currentCustomerId?: number | null
  contractId?: number | null
}

export type Booking = {
  id: number
  customerId: number
  roomId: number
  checkOutDate: string
  depositAmount: number
  rentPrice: number
  status: 'CONFIRMED' | 'CHECKED_IN' | string
  contractId?: number | null
  invoiceId?: number | null
}

export type AuthResponse = {
  customerId: number
  token: string
  expiresAt: string
}

export type Customer = {
  id: number
  fullName: string
  phone: string
  role: 'USER' | 'ADMIN' | string
  createdAt: string
}

export type MonthlyInvoice = {
  id: number
  contractId: number
  yearMonth: string
  amount: number
  paidAmount: number
  status: 'UNPAID' | 'PARTIALLY_PAID' | 'PAID' | string
}

export type Payment = {
  id: number
  monthlyInvoiceId: number
  amount: number
  status: 'PENDING' | 'SUCCESS' | 'FAILED' | string
  provider: string
  providerTransactionCode?: string | null
  redirectUrl?: string | null
}
