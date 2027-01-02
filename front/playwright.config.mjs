import { defineConfig, devices } from '@playwright/test';

const mvnw = process.platform === 'win32' ? 'mvnw.cmd' : './mvnw';

export default defineConfig({
  testDir: 'e2e',
  // Sans nouvel essai : un test qui échoue une fois sur deux cache un vrai problème
  retries: 0,
  reporter: [['list'], ['html', { open: 'never' }]],
  use: {
    ...devices['Desktop Chrome'],
    baseURL: 'http://localhost:4200',
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
  },

  // Playwright démarre tout, puis arrête tout. Si un port est déjà pris, il refuse de continuer
  webServer: [
    {
      // La vraie API, avec une base vide et un faux IGDB (voir TestLudopassApiApplication)
      command: `${mvnw} spring-boot:test-run`,
      cwd: '../api',
      url: 'http://localhost:8080/actuator/health',
      timeout: 180_000,
    },
    {
      // La version de production, pour vérifier aussi ce qui change à la construction
      command: 'npm start -- --configuration production',
      url: 'http://localhost:4200',
      timeout: 120_000,
    },
  ],
});
