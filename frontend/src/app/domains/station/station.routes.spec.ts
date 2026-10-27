import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { provideTestAppConfig } from '@app/core/config/testing/provide-test-app-config';
import { Contacts } from './features/contacts/contacts';
import { Hobbies } from './features/hobbies/hobbies';
import { Home } from './features/home/home';
import { Projects } from './features/projects/projects';
import { UnderReconstruction } from './features/under-reconstruction/under-reconstruction';
import { stationRoutes } from './station.routes';

describe('station.routes', () => {
  let harness: RouterTestingHarness;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      // Home renders the nearby-stations card, which fetches its contacts.
      providers: [
        provideRouter(stationRoutes),
        provideTestAppConfig(),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });

    harness = await RouterTestingHarness.create();
  });

  it('resolves / to Home', async () => {
    const home = await harness.navigateByUrl('/', Home);
    expect(home).toBeInstanceOf(Home);
  });

  it('resolves /projects to Projects', async () => {
    const projects = await harness.navigateByUrl('/projects', Projects);
    expect(projects).toBeInstanceOf(Projects);
  });

  it('resolves a facility URL to the under-reconstruction page', async () => {
    const page = await harness.navigateByUrl('/projects/personal-site', UnderReconstruction);
    expect(page).toBeInstanceOf(UnderReconstruction);
  });

  it('matches any facility slug, not just one that is served', async () => {
    // The fallback exists so that every structure on the map can be walked
    // into, including one whose slug the station no longer serves.
    const page = await harness.navigateByUrl('/projects/nonsense', UnderReconstruction);
    expect(page).toBeInstanceOf(UnderReconstruction);
  });

  it('orders the fallback below the index it would otherwise swallow', () => {
    // Route order is the whole mechanism by which a project's own domain
    // overtakes this fallback, so the order is asserted rather than trusted:
    // `projects/:slug` above `projects` would be harmless here, but a real
    // project route added below the fallback would never be reached.
    const paths = stationRoutes.map((route) => route.path);

    expect(paths.indexOf('projects')).toBeLessThan(paths.indexOf('projects/:slug'));
  });

  it('resolves /hobbies to Hobbies', async () => {
    const hobbies = await harness.navigateByUrl('/hobbies', Hobbies);
    expect(hobbies).toBeInstanceOf(Hobbies);
  });

  it('resolves /contacts to Contacts', async () => {
    const contacts = await harness.navigateByUrl('/contacts', Contacts);
    expect(contacts).toBeInstanceOf(Contacts);
  });
});
