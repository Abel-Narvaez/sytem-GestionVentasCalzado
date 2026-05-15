import { Routes } from '@angular/router';

export const PEDIDOS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./pedidos-list/pedidos-list')
        .then(m => m.PedidosListComponent)
  },
  {
    path: 'nuevo',
    loadComponent: () =>
      import('./pedido-form/pedido-form')
        .then(m => m.PedidoFormComponent)
  },
];