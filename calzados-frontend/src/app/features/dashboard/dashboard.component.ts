import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { ClienteService } from '../../core/services/cliente.service';
import { ProductoService } from '../../core/services/producto.service';
import { PedidoService } from '../../core/services/pedido.service';
import { PedidoResponse, EstadoPedido } from '../../core/models/pedido.model';
import { ProductoResponse } from '../../core/models/producto.model';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    MatCardModule,
    MatIconModule,
    MatButtonModule,
    MatProgressBarModule,
    MatTableModule,
    MatChipsModule,
  ],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class DashboardComponent implements OnInit {
  private clienteService  = inject(ClienteService);
  private productoService = inject(ProductoService);
  private pedidoService   = inject(PedidoService);

  loading = signal(true);

  // Métricas
  totalClientes    = signal(0);
  clientesNuevos   = signal(0);
  totalProductos   = signal(0);
  productosStockBajo = signal(0);
  totalPedidos     = signal(0);
  pedidosPendientes  = signal(0);
  pedidosEnProduccion= signal(0);
  pedidosEntregados  = signal(0);

  // Datos para tablas
  pedidosRecientes  = signal<PedidoResponse[]>([]);
  productosStockBajoLista = signal<ProductoResponse[]>([]);

  columnasPedidos  = ['id', 'cliente', 'costoTotal', 'estado', 'fechaEntrega'];
  columnasProductos= ['modelo', 'temporada', 'stock', 'precio'];

  ngOnInit(): void {
    forkJoin({
      clientes:  this.clienteService.getAll(),
      productos: this.productoService.getAll(),
      pedidos:   this.pedidoService.getAll(),
    }).subscribe({
      next: ({ clientes, productos, pedidos }) => {
        // Clientes
        this.totalClientes.set(clientes.length);
        this.clientesNuevos.set(clientes.filter(c => c.esNuevo).length);

        // Productos
        this.totalProductos.set(productos.length);
        const stockBajo = productos.filter(p => p.stock <= 5);
        this.productosStockBajo.set(stockBajo.length);
        this.productosStockBajoLista.set(stockBajo);

        // Pedidos
        this.totalPedidos.set(pedidos.length);
        this.pedidosPendientes.set(
          pedidos.filter(p => p.estado === 'PENDIENTE' || p.estado === 'REGISTRADO').length
        );
        this.pedidosEnProduccion.set(
          pedidos.filter(p => p.estado === 'EN_PRODUCCION' || p.estado === 'PAGADO').length
        );
        this.pedidosEntregados.set(
          pedidos.filter(p => p.estado === 'ENTREGADO').length
        );

        // Últimos 5 pedidos
        this.pedidosRecientes.set(
          [...pedidos].sort((a, b) => b.idPedido - a.idPedido).slice(0, 5)
        );

        this.loading.set(false);
      }
    });
  }

  colorEstado(estado: EstadoPedido): string {
    const colores: Record<string, string> = {
      'PENDIENTE':     '#78909c',
      'REGISTRADO':    '#1565c0',
      'PAGADO':        '#2e7d32',
      'EN_PRODUCCION': '#e65100',
      'ENTREGADO':     '#1b5e20',
      'ANULADO':       '#b71c1c',
    };
    return colores[estado] ?? '#999';
  }
}