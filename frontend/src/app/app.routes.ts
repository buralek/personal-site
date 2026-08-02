import { Routes } from '@angular/router';

import { Home } from './features/home/home';

export const routes: Routes = [
  { path: '', component: Home, title: 'Home' },
  {
    path: 'projects',
    loadComponent: () => import('./features/projects/projects').then((m) => m.Projects),
    title: 'Projects',
  },
  {
    path: 'hobbies',
    loadComponent: () => import('./features/hobbies/hobbies').then((m) => m.Hobbies),
    title: 'Hobbies',
  },
  {
    path: 'contact',
    loadComponent: () => import('./features/contact/contact').then((m) => m.Contact),
    title: 'Contact',
  },
];
