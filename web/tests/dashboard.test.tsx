import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { DashboardPage } from '../src/pages/DashboardPage'

vi.mock('../src/lib/api', () => {
  class ApiNetworkError extends Error {}
  return {
    ApiNetworkError,
    api: {
      dashboard: vi.fn(),
      listAccounts: vi.fn(),
    }
  }
})

import { api, ApiNetworkError } from '../src/lib/api'
const mockedApi = api as unknown as { dashboard: ReturnType<typeof vi.fn>; listAccounts: ReturnType<typeof vi.fn> }

describe('DashboardPage', () => {
  beforeEach(() => vi.resetAllMocks())

  it('shows empty state when there are no accounts', async () => {
    mockedApi.dashboard.mockResolvedValue({ month: '2026-05', incomeTotal: '0.0000', expenseTotal: '0.0000', netBalance: '0.0000', categoryBreakdown: [], transactions: [] })
    mockedApi.listAccounts.mockResolvedValue([])
    render(<MemoryRouter initialEntries={['/?month=2026-05']}><DashboardPage offline={false} /></MemoryRouter>)
    expect(await screen.findByText('Crie sua primeira conta manual')).toBeInTheDocument()
  })

  it('shows error state when loading fails', async () => {
    mockedApi.dashboard.mockRejectedValue(new Error('falha de rede'))
    mockedApi.listAccounts.mockResolvedValue([])
    render(<MemoryRouter initialEntries={['/?month=2026-05']}><DashboardPage offline={false} /></MemoryRouter>)
    expect(await screen.findByText('Não foi possível carregar o painel.')).toBeInTheDocument()
    expect(screen.getByText('falha de rede')).toBeInTheDocument()
  })

  it('shows explicit offline state when the API is unreachable', async () => {
    mockedApi.dashboard.mockRejectedValue(new ApiNetworkError())
    mockedApi.listAccounts.mockResolvedValue([])
    render(<MemoryRouter initialEntries={['/?month=2026-05']}><DashboardPage offline={false} /></MemoryRouter>)
    expect(await screen.findByText('Sem conexão com a API. Os dados financeiros não ficam salvos no dispositivo.')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Tentar novamente' })).toBeInTheDocument()
  })

  it('shows offline banner when navigator is offline', async () => {
    mockedApi.dashboard.mockResolvedValue({ month: '2026-05', incomeTotal: '0.0000', expenseTotal: '0.0000', netBalance: '0.0000', categoryBreakdown: [], transactions: [] })
    mockedApi.listAccounts.mockResolvedValue([])
    render(<MemoryRouter initialEntries={['/?month=2026-05']}><DashboardPage offline={true} /></MemoryRouter>)
    expect(await screen.findByText('Sem conexão. Os valores abaixo podem estar desatualizados e novas ações não serão salvas.')).toBeInTheDocument()
  })
})
