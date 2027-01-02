import { expect, test } from '@playwright/test';

/** The path of a new player, with the real API and a real database. Only IGDB is fake */
test('a player signs up, adds a game and finishes it', async ({ page }) => {
  const password = 'une-phrase-assez-longue';

  await test.step('sign up, then sign out', async () => {
    await page.goto('/');
    await page.getByRole('link', { name: 'Créer un compte' }).click();
    await page.getByLabel('Nom (obligatoire)').fill('john');
    await page.getByLabel('Mot de passe (obligatoire)').fill(password);
    await page.getByRole('button', { name: 'Créer' }).click();
    await expect(page.getByText('Votre collection est vide')).toBeVisible();
    await page.getByRole('button', { name: 'Se déconnecter' }).click();
  });

  await test.step('sign in', async () => {
    await expect(page.getByRole('heading', { name: 'Se connecter' })).toBeVisible();
    await page.getByLabel('Nom').fill('john');
    await page.getByLabel('Mot de passe', { exact: true }).fill(password);
    await page.getByRole('button', { name: 'Se connecter' }).click();
    await expect(page.getByRole('heading', { name: 'Ma collection' })).toBeVisible();
  });

  await test.step('find a game and add it', async () => {
    await page.getByRole('link', { name: 'Ajouter un jeu' }).click();
    await page.getByLabel('Titre du jeu').fill('celeste');
    await page.getByRole('button', { name: 'Rechercher' }).click();
    await page.getByRole('button', { name: 'Choisir Celeste' }).click();
    await page.getByLabel('Plateforme').selectOption('PC');
    await page.getByLabel('Statut').selectOption('En cours');
    await page.getByRole('button', { name: 'Ajouter' }).click();
    await expect(page.getByText('est dans votre collection')).toBeVisible();
    await expect(page.getByText('PC, en cours')).toBeVisible();
  });

  await test.step('finish the game', async () => {
    await page.getByRole('button', { name: 'Modifier Celeste' }).click();
    await page.getByRole('listitem').getByLabel('Statut').selectOption('Terminé');
    await page.getByLabel('Note sur 10').selectOption('9');
    await page.getByLabel('Temps de jeu (heures)').fill('12');
    await page.getByRole('button', { name: 'Enregistrer' }).click();
    await expect(page.getByText('PC, terminé le')).toBeVisible();
  });

  await test.step('see it in the dashboard', async () => {
    await page.getByRole('link', { name: 'Tableau de bord' }).click();
    await expect(page.getByText('9/10')).toBeVisible();
    await expect(page.getByText('12 h')).toBeVisible();
    await expect(page.getByRole('row', { name: 'Terminé 1' })).toBeVisible();
  });
});
