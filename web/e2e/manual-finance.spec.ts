import { expect, test, type Page } from '@playwright/test'

const month = '2026-05'

async function expectNoHorizontalOverflow(page: Page) {
  const overflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)
  expect(overflow).toBeLessThanOrEqual(1)
}

test('manual finance flow with fixed dates', async ({ page }, testInfo) => {
  const stamp = Date.now()
  const email = `e2e-${stamp}@klyn.local`
  const name = `E2E ${stamp}`
  const evidence = (label: string) => `../docs/evidence/${label}-${testInfo.project.name}.png`

  await page.goto(`/entrar?email=${encodeURIComponent(email)}&name=${encodeURIComponent(name)}`)
  await expect(page.getByRole('heading', { name: 'Entrar no espaço pessoal' })).toBeVisible()
  await expect(page.getByRole('textbox')).toHaveValue(`Pessoa Klyn (${email})`)
  await page.getByRole('button', { name: 'Entrar no Klyn' }).click()

  await expect(page.getByRole('heading', { name: 'Visão mensal' })).toBeVisible()
  await expect(page.getByText('Crie sua primeira conta manual')).toBeVisible()
  await expectNoHorizontalOverflow(page)
  await page.screenshot({ path: evidence('dashboard-empty'), fullPage: true })

  await page.getByRole('link', { name: 'Criar conta' }).click()
  await page.getByLabel('Nome da conta').fill('Conta principal')
  await page.getByLabel('Saldo inicial (R$)').fill('1000,00')
  await page.getByRole('button', { name: 'Criar conta' }).click()
  await expect(page.getByText('Conta criada.')).toBeVisible()
  await expect(page.getByText('Conta principal')).toBeVisible()

  await page.getByRole('navigation', { name: 'Principal' }).getByRole('link', { name: 'Registrar despesa' }).click()
  await expect(page.getByRole('heading', { name: 'Registrar despesa' })).toBeVisible()
  await page.getByLabel('Valor (R$)').fill('89,90')
  await page.getByLabel('Data').fill('2026-05-10')
  await page.getByLabel('Descrição').fill('Mercado')
  await page.getByLabel('Estabelecimento (opcional)').fill('Mercado Central')
  await page.getByLabel('Conta').first().selectOption({ label: 'Conta principal' })
  await page.getByLabel('Categoria').selectOption({ label: 'Alimentação' })
  await expectNoHorizontalOverflow(page)
  await page.screenshot({ path: evidence('add-expense'), fullPage: true })
  await page.getByRole('button', { name: 'Salvar despesa' }).click()

  await expect(page).toHaveURL(/\?saved=1/)
  await expect(page.getByText('Despesa registrada. O painel foi atualizado.')).toBeVisible()
  await page.getByRole('textbox', { name: 'Mês' }).fill(month)
  await expect(page).toHaveURL(new RegExp(`month=${month}`))

  const summary = page.getByRole('region', { name: 'Resumo do mês' })
  await expect(summary.getByText('R$ 89,90', { exact: true })).toBeVisible()
  await expect(page.getByText('Alimentação', { exact: true }).first()).toBeVisible()
  await expect(page.getByText('Mercado', { exact: true })).toBeVisible()
  await expect(page.getByText('10/05/2026')).toBeVisible()
  await expectNoHorizontalOverflow(page)
  await page.screenshot({ path: evidence('dashboard-populated'), fullPage: true })

  await page.getByRole('textbox', { name: 'Mês' }).fill('2026-04')
  await expect(page.getByText('Nenhuma movimentação neste mês')).toBeVisible()
  await expectNoHorizontalOverflow(page)
  await page.screenshot({ path: evidence('dashboard-empty-month'), fullPage: true })
})
