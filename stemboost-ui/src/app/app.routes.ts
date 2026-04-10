import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { learnerGuard } from './guards/role.guard';
import { guestGuard } from './guards/guest.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login.component').then(m => m.LoginComponent),
    canActivate: [guestGuard]
  },
  {
    path: 'sign-up',
    loadComponent: () => import('./pages/sign-up/sign-up.component').then(m => m.SignUpComponent),
    canActivate: [guestGuard]
  },
  {
    path: 'paths',
    loadComponent: () => import('./pages/all-paths/all-paths.component').then(m => m.AllPathsComponent),
    canActivate: [authGuard, learnerGuard]
  },
  {
    path: 'my-paths',
    loadComponent: () => import('./pages/my-paths/my-paths.component').then(m => m.MyPathsComponent),
    canActivate: [authGuard, learnerGuard]
  },
  {
    path: 'paths/:id',
    loadComponent: () => import('./pages/path-detail/path-detail.component').then(m => m.PathDetailComponent),
    canActivate: [authGuard, learnerGuard]
  },
  {
    path: 'profile',
    loadComponent: () => import('./pages/profile/profile.component').then(m => m.ProfileComponent),
    canActivate: [authGuard, learnerGuard]
  },
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },
  {
    path: '**',
    redirectTo: 'login'
  }
];
