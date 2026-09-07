import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { Contacts } from './features/contacts/contacts';
import { Hobbies } from './features/hobbies/hobbies';
import { Home } from './features/home/home';
import { Projects } from './features/projects/projects';
import { stationRoutes } from './station.routes';

describe('station.routes', () => {
  let harness: RouterTestingHarness;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      // Home renders the nearby-stations card, which fetches its contacts.
      providers: [provideRouter(stationRoutes), provideHttpClient(), provideHttpClientTesting()],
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

  it('resolves /hobbies to Hobbies', async () => {
    const hobbies = await harness.navigateByUrl('/hobbies', Hobbies);
    expect(hobbies).toBeInstanceOf(Hobbies);
  });

  it('resolves /contacts to Contacts', async () => {
    const contacts = await harness.navigateByUrl('/contacts', Contacts);
    expect(contacts).toBeInstanceOf(Contacts);
  });
});
