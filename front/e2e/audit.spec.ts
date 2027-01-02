import AxeBuilder from '@axe-core/playwright';
import { expect, test } from '@playwright/test';

test('every page is accessible and follows the Content Security Policy', async ({ page }) => {
  const refused: string[] = [];
  page.on('console', (message) => {
    if (message.text().includes('Content Security Policy')) {
      refused.push(message.text());
    }
  });

  /** Waits for the title of the page, then looks for accessibility problems */
  async function check(title: string): Promise<void> {
    await expect(page.getByRole('heading', { level: 1, name: title })).toBeVisible();
    const { violations } = await new AxeBuilder({ page }).analyze();
    const found = violations.map(({ id, nodes }) => `${id} : ${nodes.map((node) => node.target)}`);
    expect.soft(found, title).toEqual([]);
  }

  await page.goto('/connexion');
  await check('Se connecter');

  await page.goto('/inscription');
  await page.getByRole('button', { name: 'Créer' }).click();
  await check('Créer un compte');
  await page.getByLabel('Nom (obligatoire)').fill('lou');
  await page.getByLabel('Mot de passe (obligatoire)').fill('une-phrase-assez-longue');
  await page.getByRole('button', { name: 'Créer' }).click();
  await check('Ma collection');

  await page.goto('/catalogue/ajouter');
  await page.getByRole('button', { name: 'Enregistrer' }).click();
  await check('Ajouter un jeu au catalogue');

  await page.goto('/catalogue/rechercher?titre=celeste');
  await expect(page.getByText('1 jeu trouvé')).toBeVisible();
  await check('Rechercher un jeu');
  await page.getByRole('button', { name: 'Choisir Celeste' }).click();
  await check('Ajouter " Celeste " à ma collection');
  await page.getByLabel('Plateforme').selectOption('PC');
  await page.getByRole('button', { name: 'Ajouter' }).click();

  await page.getByRole('button', { name: 'Modifier Celeste' }).click();
  await check('Ma collection');

  await page.goto('/catalogue');
  await expect(page.getByText('Celeste').first()).toBeVisible();
  await check('Catalogue');

  await page.goto('/tableau-de-bord');
  await expect(page.getByRole('table').first()).toBeVisible();
  await check('Tableau de bord');

  await page.goto('/nowhere');
  await check('Page introuvable');

  expect(refused).toEqual([]);
});
