import { useEffect, useMemo, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { api, ApiNetworkError, type Account, type Dashboard } from '../lib/api'
import { currentMonthSaoPaulo, formatBrl, formatDate, monthLabel, shiftMonth } from '../lib/format'

export function DashboardPage({ offline }: { offline: boolean }) {
  const [params, setParams] = useSearchParams()
  const month = params.get('month') || currentMonthSaoPaulo()
  const [data, setData] = useState<Dashboard | null>(null)
  const [accounts, setAccounts] = useState<Account[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [apiUnreachable, setApiUnreachable] = useState(false)
  const [reloadKey, setReloadKey] = useState(0)
  const saved = params.get('saved') === '1'

  useEffect(() => {
    let active = true
    setLoading(true)
    setError(null)
    setApiUnreachable(false)
    Promise.all([api.dashboard(month), api.listAccounts()])
      .then(([d, a]) => { if (active) { setData(d); setAccounts(a) } })
      .catch(e => {
        if (!active) return
        if (e instanceof ApiNetworkError) setApiUnreachable(true)
        setError(e instanceof Error ? e.message : 'Não foi possível carregar o painel.')
      })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [month, reloadKey])

  function setMonth(next: string) {
    const nextParams = new URLSearchParams(params)
    nextParams.set('month', next)
    nextParams.delete('saved')
    setParams(nextParams)
  }

  const hasAccounts = accounts.length > 0
  const hasTransactions = (data?.transactions.length ?? 0) > 0
  const netClass = useMemo(() => {
    if (!data) return ''
    return Number(data.netBalance) < 0 ? 'negative' : 'positive'
  }, [data])

  return (
    <div className="page-grid">
      <div className="page-header dashboard-header">
        <div>
          <p className="eyebrow">Espaço pessoal</p>
          <h1>Visão mensal</h1>
          <p className="muted">Acompanhe entradas, saídas e saldo líquido do mês. Cada valor vem das suas movimentações.</p>
        </div>
        <div className="month-picker" aria-label="Seleção de mês">
          <button className="btn btn-ghost" onClick={() => setMonth(shiftMonth(month, -1))} aria-label="Mês anterior">←</button>
          <div className="month-label">
            <span className="month-name">{monthLabel(month)}</span>
            <input aria-label="Mês" className="month-input" type="month" value={month} onChange={e => e.target.value && setMonth(e.target.value)} />
          </div>
          <button className="btn btn-ghost" onClick={() => setMonth(shiftMonth(month, 1))} aria-label="Próximo mês">→</button>
        </div>
      </div>

      {saved && <div className="alert alert-success" role="status">Despesa registrada. O painel foi atualizado.</div>}
      {apiUnreachable && <div className="alert alert-warn" role="status">Sem conexão com a API. Os dados financeiros não ficam salvos no dispositivo.</div>}
      {error && <div className="alert alert-error" role="alert">
        <div>
          <strong>Não foi possível carregar o painel.</strong>
          <div>{error}</div>
        </div>
        <button className="btn btn-ghost" onClick={() => setReloadKey(k => k + 1)}>Tentar novamente</button>
      </div>}
      {offline && <div className="alert alert-warn" role="status">Sem conexão. Os valores abaixo podem estar desatualizados e novas ações não serão salvas.</div>}

      {loading && <div className="loading-state" role="status">Carregando visão mensal...</div>}

      {!loading && !error && data && (
        <>
          <section className="summary-grid" aria-label="Resumo do mês">
            <article className="card summary-card">
              <p className="summary-label">Entradas</p>
              <p className="summary-value income">{formatBrl(data.incomeTotal)}</p>
              <p className="muted">Total recebido no mês</p>
            </article>
            <article className="card summary-card">
              <p className="summary-label">Saídas</p>
              <p className="summary-value expense">{formatBrl(data.expenseTotal)}</p>
              <p className="muted">Total gasto no mês</p>
            </article>
            <article className="card summary-card highlight">
              <p className="summary-label">Saldo líquido</p>
              <p className={`summary-value ${netClass}`}>{formatBrl(data.netBalance)}</p>
              <p className="muted">Entradas menos saídas</p>
            </article>
          </section>

          {!hasAccounts && (
            <section className="card empty-state hero-empty">
              <p className="eyebrow">Primeiro passo</p>
              <h2>Crie sua primeira conta manual</h2>
              <p className="muted">Seu espaço pessoal está pronto. Adicione uma conta em BRL para começar a registrar movimentações.</p>
              <div className="actions">
                <Link className="btn btn-primary" to="/contas">Criar conta</Link>
              </div>
            </section>
          )}

          {hasAccounts && !hasTransactions && (
            <section className="card empty-state">
              <p className="empty-title">Nenhuma movimentação neste mês</p>
              <p className="muted">Registre uma despesa para ver os totais e a categoria no painel.</p>
              <div className="actions">
                <Link className="btn btn-primary" to="/despesas/nova">Registrar despesa</Link>
                <Link className="btn btn-ghost" to="/contas">Ver contas</Link>
              </div>
            </section>
          )}

          <div className="two-col">
            <section className="card">
              <div className="section-head">
                <h2>Por categoria</h2>
                <span className="muted">Saídas do mês</span>
              </div>
              {data.categoryBreakdown.length === 0 ? (
                <p className="muted">As categorias aparecem quando houver despesas no mês.</p>
              ) : (
                <ul className="list">
                  {data.categoryBreakdown.map(item => (
                    <li key={item.category} className="list-row">
                      <div className="list-title">{item.category}</div>
                      <div className="money expense">{formatBrl(item.amount)}</div>
                    </li>
                  ))}
                </ul>
              )}
            </section>

            <section className="card">
              <div className="section-head">
                <h2>Movimentações</h2>
                <span className="muted">{data.transactions.length} item(ns)</span>
              </div>
              {data.transactions.length === 0 ? (
                <p className="muted">Nenhuma movimentação encontrada para {monthLabel(month).toLowerCase()}.</p>
              ) : (
                <ul className="list">
                  {data.transactions.map(t => (
                    <li key={t.id} className="list-row tx-row">
                      <div>
                        <div className="list-title">{t.description}</div>
                        <div className="muted tx-meta">
                          <span>{formatDate(t.occurredOn)}</span>
                          <span>{t.categoryName}</span>
                          {t.accountName && <span>{t.accountName}</span>}
                        </div>
                      </div>
                      <div className={`money ${t.type === 'EXPENSE' ? 'expense' : 'income'}`}>
                        {t.type === 'EXPENSE' ? '−' : '+'} {formatBrl(t.amount)}
                      </div>
                    </li>
                  ))}
                </ul>
              )}
            </section>
          </div>
        </>
      )}
    </div>
  )
}
