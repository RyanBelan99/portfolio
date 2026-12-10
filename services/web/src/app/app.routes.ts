import { Routes } from '@angular/router';

import { profile } from './profile';

export const routes: Routes = [
  {
    path: '',
    title: profile.name,
    loadComponent: () => import('./projects/project-list/project-list').then((m) => m.ProjectList),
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
