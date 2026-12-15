import { useState } from 'react'

export function LoginPage({ onLogin, offline, identity }: { onLogin: () => Promise<void>; offline: boolean; identity: string }) {
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function submit(e: React.FormEvent) {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      await onLogin()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Não foi possível entrar.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-layout">
      <section className="login-hero">
        <p className="eyebrow">Finanças pessoais no Brasil</p>
        <h1>Seu mês financeiro, sem ruído.</h1>
        <p className="lead">Acompanhe contas, despesas e saldo mensal em reais. Comece manualmente, com clareza sobre cada valor.</p>
        <ul className="hero-points">
          <li><strong>Visão mensal</strong><span>Entradas, saídas e saldo líquido do mês.</span></li>
          <li><strong>Rastreável</strong><span>Cada total vem das suas movimentações.</span></li>
          <li><strong>Pessoal por padrão</strong><span>Seu espaço financeiro começa privado.</span></li>
        </ul>
      </section>
      <section className="card login-card" aria-labelledby="login-title">
        <p className="eyebrow">Acesso local</p>
        <h2 id="login-title">Entrar no espaço pessoal</h2>
        <p className="muted">Este ambiente usa uma identidade de desenvolvimento local. A integração OIDC real fica atrás da mesma fronteira de autenticação.</p>
        {error && <div className="alert alert-error" role="alert">{error}</div>}
        {offline && <div className="alert alert-warn" role="status">Sem conexão. Conecte-se para entrar.</div>}
        <form onSubmit={submit} className="stack">
          <label className="field">
            <span>Identidade</span>
            <input value={`Pessoa Klyn (${identity})`} readOnly aria-readonly="true" />
          </label>
          <button className="btn btn-primary" type="submit" disabled={loading || offline}>
            {loading ? 'Entrando...' : 'Entrar no Klyn'}
          </button>
        </form>
        <p className="fine-print">Ao entrar, criamos seu espaço pessoal se ele ainda não existir.</p>
      </section>
    </div>
  )
}
