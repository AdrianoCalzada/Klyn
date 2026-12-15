import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, type Account, type Category } from '../lib/api'
import { parseMoney } from '../lib/format'

export function NewExpensePage({ offline }: { offline: boolean }) {
  const navigate = useNavigate()
  const [accounts, setAccounts] = useState<Account[]>([])
  const [categories, setCategories] = useState<Category[]>([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [amount, setAmount] = useState('')
  const [occurredOn, setOccurredOn] = useState(new Date().toLocaleDateString('en-CA', { timeZone: 'America/Sao_Paulo' }))
  const [description, setDescription] = useState('')
  const [merchant, setMerchant] = useState('')
  const [accountId, setAccountId] = useState('')
  const [categoryId, setCategoryId] = useState('')

  useEffect(() => {
    Promise.all([api.listAccounts(), api.listCategories()])
      .then(([a, c]) => { setAccounts(a); setCategories(c); if (a[0]) setAccountId(a[0].id) })
      .catch(e => setError(e instanceof Error ? e.message : 'Não foi possível carregar os dados.'))
      .finally(() => setLoading(false))
  }, [])

  async function submit(e: React.FormEvent) {
    e.preventDefault()
    setSaving(true)
    setError(null)
    try {
      const normalized = parseMoney(amount)
      await api.createTransaction({
        type: 'EXPENSE',
        amount: normalized,
        occurredOn,
        description,
        merchant: merchant || undefined,
        accountId: accountId || undefined,
        categoryId: categoryId || undefined,
      })
      navigate('/?saved=1')
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Não foi possível salvar a despesa.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="page-grid narrow">
      <div className="page-header">
        <div>
          <p className="eyebrow">Movimentação</p>
          <h1>Registrar despesa</h1>
          <p className="muted">A despesa entra no saldo mensal do mês selecionado.</p>
        </div>
      </div>

      <section className="card">
        {loading && <div className="loading-state" role="status">Carregando formulário...</div>}
        {error && <div className="alert alert-error" role="alert">{error}</div>}
        {offline && <div className="alert alert-warn" role="status">Sem conexão. Não é possível salvar agora.</div>}
        {!loading && (
          <form onSubmit={submit} className="stack">
            <div className="form-row">
              <label className="field">
                <span>Valor (R$)</span>
                <input value={amount} onChange={e => setAmount(e.target.value)} inputMode="decimal" placeholder="0,00" required />
                <small className="muted">Use vírgula ou ponto decimal. Ex.: 89,90</small>
              </label>
              <label className="field">
                <span>Data</span>
                <input type="date" value={occurredOn} onChange={e => setOccurredOn(e.target.value)} required />
              </label>
            </div>
            <label className="field">
              <span>Descrição</span>
              <input value={description} onChange={e => setDescription(e.target.value)} placeholder="Ex.: Mercado da semana" required maxLength={255} />
            </label>
            <label className="field">
              <span>Estabelecimento (opcional)</span>
              <input value={merchant} onChange={e => setMerchant(e.target.value)} placeholder="Ex.: Supermercado" maxLength={255} />
            </label>
            <div className="form-row">
              <label className="field">
                <span>Conta</span>
                <select value={accountId} onChange={e => setAccountId(e.target.value)}>
                  <option value="">Sem conta</option>
                  {accounts.map(a => <option key={a.id} value={a.id}>{a.name}</option>)}
                </select>
              </label>
              <label className="field">
                <span>Categoria</span>
                <select value={categoryId} onChange={e => setCategoryId(e.target.value)}>
                  <option value="">Sem categoria</option>
                  {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
              </label>
            </div>
            {accounts.length === 0 && <p className="muted">Dica: crie uma conta primeiro para vincular a despesa. Você também pode registrar sem conta.</p>}
            <div className="actions">
              <button className="btn btn-primary" type="submit" disabled={saving || offline || !amount || !description.trim()}>
                {saving ? 'Salvando...' : 'Salvar despesa'}
              </button>
              <button className="btn btn-ghost" type="button" onClick={() => navigate('/')}>Cancelar</button>
            </div>
          </form>
        )}
      </section>
    </div>
  )
}
