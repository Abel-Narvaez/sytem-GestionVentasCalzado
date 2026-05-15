import { Routes } from '@angular/router';

export const CLIENTES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./clientes-list/clientes-list')
        .then(m => m.ClientesListComponent)
  },
  {
    path: 'nuevo',
    loadComponent: () =>
      import('./cliente-form/cliente-form')
        .then(m => m.ClienteFormComponent)
  },
  {
    path: 'editar/:id',
    loadComponent: () =>
      import('./cliente-form/cliente-form')
        .then(m => m.ClienteFormComponent)
  },
];