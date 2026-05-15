import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login.component')
        .then(m => m.LoginComponent)
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/dashboard/dashboard.component')
        .then(m => m.DashboardComponent)
  },
  {
    path: 'clientes',
    canActivate: [authGuard],
    loadChildren: () =>
      import('./features/clientes/clientes.routes')
        .then(m => m.CLIENTES_ROUTES)
  },
  {
    path: 'productos',
    canActivate: [authGuard],
    loadChildren: () =>
      import('./features/productos/productos.routes')
        .then(m => m.PRODUCTOS_ROUTES)
  },
  {
    path: 'pedidos',
    canActivate: [authGuard],
    loadChildren: () =>
      import('./features/pedidos/pedidos.routes')
        .then(m => m.PEDIDOS_ROUTES)
  },
  {
    path: 'usuarios',
    canActivate: [authGuard, roleGuard('ADMIN')],
    loadComponent: () =>
      import('./features/usuarios/usuarios')
        .then(m => m.UsuariosComponent)
  },
];