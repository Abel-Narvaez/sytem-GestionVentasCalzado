import { Routes } from '@angular/router';

export const PRODUCTOS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./productos-list/productos-list')
        .then(m => m.ProductosListComponent)
  },
  {
    path: 'nuevo',
    loadComponent: () =>
      import('./producto-form/producto-form')
        .then(m => m.ProductoFormComponent)
  },
  {
    path: 'editar/:id',
    loadComponent: () =>
      import('./producto-form/producto-form')
        .then(m => m.ProductoFormComponent)
  },
];