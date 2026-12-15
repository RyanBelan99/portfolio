import { Routes } from '@angular/router';

import { profile } from './profile';

export const routes: Routes = [
  {
    path: '',
    // Matches the <title> in index.html, which crawlers see before this runs.
    title: `${profile.name} · ${profile.role}`,
    loadComponent: () => import('./home/home').then((m) => m.Home),
  },
  {
    // The page sets its own title once the project has loaded.
    path: 'projects/:name',
    loadComponent: () =>
      import('./projects/project-detail/project-detail').then((m) => m.ProjectDetailPage),
  },
  {
    path: '**',
    title: `Not found · ${profile.name}`,
    loadComponent: () => import('./not-found/not-found').then((m) => m.NotFound),
  },
];
