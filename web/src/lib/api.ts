export type SessionUser = { id: string; email: string; displayName: string; householdId: string }
export type Account = { id: string; name: string; type: string; currency: string; openingBalance: string }
export type Category = { id: string; name: string; kind: string }
export type Transaction = {
  id: string; type: 'INCOME' | 'EXPENSE'; amount: string; currency: string; occurredOn: string;
  description: string; merchant: string | null; accountId: string | null; accountName: string | null;
  categoryId: string | null; categoryName: string;
}
export type Dashboard = {
  month: string; incomeTotal: string; expenseTotal: string; netBalance: string;
  categoryBreakdown: { category: string; amount: string }[];
  transactions: Transaction[];
}

export class ApiNetworkError extends Error {
  constructor() {
    super('Sem conexão com o servidor. Verifique sua internet e tente novamente.')
    this.name = 'ApiNetworkError'
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let res: Response
  try {
    res = await fetch(path, {
      credentials: 'include',
      headers: { 'Content-Type': 'application/json', ...(init?.headers || {}) },
      ...init,
    })
  } catch {
    throw new ApiNetworkError()
  }
  if (!res.ok) {
    let message = 'Não foi possível concluir a solicitação.'
    try {
      const body = await res.json()
      if (body?.message) message = body.message
    } catch {}
    throw new Error(message)
  }
  if (res.status === 204) return undefined as T
  return res.json() as Promise<T>
}

export const api = {
  me: () => request<SessionUser>('/api/me'),
  devLogin: (email?: string, name?: string) => {
    const query = new URLSearchParams()
    if (email) query.set('email', email)
    if (name) query.set('name', name)
    const suffix = query.toString()
    return request<SessionUser>(`/api/dev/login${suffix ? `?${suffix}` : ''}`, { method: 'POST' })
  },
  logout: () => request<void>('/api/auth/logout', { method: 'POST' }),
  listAccounts: () => request<Account[]>('/api/accounts'),
  createAccount: (body: { name: string; type: string; openingBalance: string }) => request<Account>('/api/accounts', { method: 'POST', body: JSON.stringify(body) }),
  listCategories: () => request<Category[]>('/api/categories'),
  listTransactions: () => request<Transaction[]>('/api/transactions'),
  createTransaction: (body: { type: 'INCOME' | 'EXPENSE'; amount: string; occurredOn: string; description: string; merchant?: string; accountId?: string; categoryId?: string }) =>
    request<Transaction>('/api/transactions', { method: 'POST', body: JSON.stringify(body) }),
  dashboard: (month: string) => request<Dashboard>(`/api/dashboard?month=${encodeURIComponent(month)}`),
}
