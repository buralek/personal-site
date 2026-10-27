import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from '@app/app.config';
import { App } from '@app/app';
import { APP_CONFIG } from '@app/core/config/app-config';
import { loadAppConfig } from '@app/core/config/load-app-config';

// No fallback host: a failed load means no app, with the reason in the console.
loadAppConfig()
  .then((config) =>
    bootstrapApplication(App, {
      ...appConfig,
      providers: [...appConfig.providers, { provide: APP_CONFIG, useValue: config }],
    }),
  )
  .catch((err) => console.error(err));
