import { useEffect, useState } from 'react'
import { Link, Navigate, Route, Routes, useLocation, useNavigate } from 'react-router-dom'
import { api, ApiNetworkError, type SessionUser } from './lib/api'
import { LoginPage } from './pages/LoginPage'
import { DashboardPage } from './pages/DashboardPage'
import { AccountsPage } from './pages/AccountsPage'
import { NewExpensePage } from './pages/NewExpensePage'

export function App() {
  const [user, setUser] = useState<SessionUser | null>(null)
  const [loading, setLoading] = useState(true)
  const [apiUnreachable, setApiUnreachable] = useState(false)
  const [offline, setOffline] = useState(!navigator.onLine)
  const navigate = useNavigate()
  const location = useLocation()

  useEffect(() => {
    const on = () => setOffline(false)
    const off = () => setOffline(true)
    window.addEventListener('online', on)
    window.addEventListener('offline', off)
    return () => { window.removeEventListener('online', on); window.removeEventListener('offline', off) }
  }, [])

  async function loadSession() {
    setLoading(true)
    setApiUnreachable(false)
    try {
      setUser(await api.me())
    } catch (e) {
      setUser(null)
      if (e instanceof ApiNetworkError) setApiUnreachable(true)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    void loadSession()
  }, [])

  async function handleLogin() {
    const params = new URLSearchParams(location.search)
    const me = await api.devLogin(params.get('email') || undefined, params.get('name') || undefined)
    setUser(me)
    navigate('/')
  }

  async function handleLogout() {
    await api.logout().catch(() => {})
    setUser(null)
    navigate('/entrar')
  }

  if (loading) {
    return <div className="shell"><div className="loading-state" role="status">Carregando seu espaço...</div></div>
  }

  if (apiUnreachable) {
    return (
      <div className="shell">
        <div className="card empty-state" role="alert">
          <p className="eyebrow">Modo offline</p>
          <h1>Sem conexão com a API</h1>
          <p className="muted">Os dados financeiros são online-first e não ficam salvos no dispositivo. Verifique sua conexão para continuar.</p>
          <div className="actions">
            <button className="btn btn-primary" type="button" onClick={() => void loadSession()}>Tentar novamente</button>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="shell">
      <a className="skip" href="#conteudo">Pular para o conteúdo</a>
      <header className="topbar">
        <Link className="brand" to="/" aria-label="Klyn início">
          <span className="brand-mark">K</span>
          <span className="brand-name">klyn</span>
        </Link>
        {user && (
          <nav className="nav" aria-label="Principal">
            <Link to="/" className={location.pathname === '/' ? 'active' : ''}>Visão mensal</Link>
            <Link to="/contas" className={location.pathname.startsWith('/contas') ? 'active' : ''}>Contas</Link>
            <Link to="/despesas/nova" className={location.pathname.startsWith('/despesas') ? 'active' : ''}>Registrar despesa</Link>
          </nav>
        )}
        <div className="topbar-right">
          {offline && <span className="pill pill-warn">Offline</span>}
          {user ? (
            <>
              <span className="user-name">{user.displayName}</span>
              <button className="btn btn-ghost" onClick={handleLogout}>Sair</button>
            </>
          ) : null}
        </div>
      </header>
      {offline && <div className="offline-banner" role="status">Você está offline. Os dados financeiros precisam de conexão e não ficam salvos no dispositivo.</div>}
      <main id="conteudo" className="main">
        <Routes>
          <Route path="/entrar" element={user ? <Navigate to="/" /> : <LoginPage onLogin={handleLogin} offline={offline} identity={new URLSearchParams(location.search).get('email') || 'dev@klyn.local'} />} />
          <Route path="/" element={user ? <DashboardPage offline={offline} /> : <Navigate to="/entrar" />} />
          <Route path="/contas" element={user ? <AccountsPage offline={offline} /> : <Navigate to="/entrar" />} />
          <Route path="/despesas/nova" element={user ? <NewExpensePage offline={offline} /> : <Navigate to="/entrar" />} />
          <Route path="*" element={<Navigate to={user ? '/' : '/entrar'} />} />
        </Routes>
      </main>
      <footer className="footer">
        <span>Klyn · espaço pessoal · BRL</span>
        <span className="muted">Dados financeiros sempre online.</span>
      </footer>
    </div>
  )
}
