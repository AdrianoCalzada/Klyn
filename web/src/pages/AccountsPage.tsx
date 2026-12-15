import { useEffect, useState } from 'react'
import { api, type Account } from '../lib/api'
import { formatBrl, parseMoney } from '../lib/format'

const TYPES = [
  { value: 'CHECKING', label: 'Conta corrente' },
  { value: 'SAVINGS', label: 'Poupança' },
  { value: 'CASH', label: 'Dinheiro' },
  { value: 'WALLET', label: 'Carteira digital' },
]

export function AccountsPage({ offline }: { offline: boolean }) {
  const [accounts, setAccounts] = useState<Account[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [name, setName] = useState('')
  const [type, setType] = useState('CHECKING')
  const [openingBalance, setOpeningBalance] = useState('0,00')
  const [saving, setSaving] = useState(false)
  const [success, setSuccess] = useState<string | null>(null)

  async function load() {
    setLoading(true)
    setError(null)
    try { setAccounts(await api.listAccounts()) }
    catch (e) { setError(e instanceof Error ? e.message : 'Não foi possível carregar as contas.') }
    finally { setLoading(false) }
  }

  useEffect(() => { load() }, [])

  async function submit(e: React.FormEvent) {
    e.preventDefault()
    setSaving(true)
    setError(null)
    setSuccess(null)
    try {
      const normalized = parseMoney(openingBalance)
      await api.createAccount({ name, type, openingBalance: normalized })
      setName('')
      setOpeningBalance('0,00')
      setSuccess('Conta criada.')
      await load()
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Não foi possível criar a conta.')
    } finally { setSaving(false) }
  }

  return (
    <div className="page-grid">
      <div className="page-header">
        <div>
          <p className="eyebrow">Contas</p>
          <h1>Suas contas</h1>
          <p className="muted">Crie contas manuais em BRL para registrar movimentações.</p>
        </div>
      </div>

      <div className="two-col">
        <section className="card">
          <h2>Nova conta</h2>
          {error && <div className="alert alert-error" role="alert">{error}</div>}
          {success && <div className="alert alert-success" role="status">{success}</div>}
          {offline && <div className="alert alert-warn" role="status">Sem conexão. Não é possível salvar agora.</div>}
          <form onSubmit={submit} className="stack">
            <label className="field">
              <span>Nome da conta</span>
              <input value={name} onChange={e => setName(e.target.value)} placeholder="Ex.: Conta principal" required maxLength={120} />
            </label>
            <label className="field">
              <span>Tipo</span>
              <select value={type} onChange={e => setType(e.target.value)}>
                {TYPES.map(t => <option key={t.value} value={t.value}>{t.label}</option>)}
              </select>
            </label>
            <label className="field">
              <span>Saldo inicial (R$)</span>
              <input value={openingBalance} onChange={e => setOpeningBalance(e.target.value)} inputMode="decimal" placeholder="0,00" />
              <small className="muted">Use vírgula ou ponto decimal. Ex.: 1500,00. Deixe 0,00 para começar vazia.</small>
            </label>
            <button className="btn btn-primary" type="submit" disabled={saving || offline || !name.trim()}>
              {saving ? 'Salvando...' : 'Criar conta'}
            </button>
          </form>
        </section>

        <section className="card">
          <div className="section-head">
            <h2>Contas cadastradas</h2>
            <span className="muted">{accounts.length} conta(s)</span>
          </div>
          {loading && <div className="loading-state" role="status">Carregando contas...</div>}
          {!loading && accounts.length === 0 && (
            <div className="empty-state">
              <p className="empty-title">Nenhuma conta ainda</p>
              <p className="muted">Crie sua primeira conta manual para começar a registrar despesas.</p>
            </div>
          )}
          {!loading && accounts.length > 0 && (
            <ul className="list">
              {accounts.map(a => (
                <li key={a.id} className="list-row">
                  <div>
                    <div className="list-title">{a.name}</div>
                    <div className="muted">{TYPES.find(t => t.value === a.type)?.label ?? a.type}</div>
                  </div>
                  <div>
                    <small className="muted">Saldo inicial</small>
                    <div className="money">{formatBrl(a.openingBalance)}</div>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </div>
  )
}
