import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { FormsModule } from '@angular/forms';
import { PedidoService } from '../../../core/services/pedido.service';
import { PedidoResponse, EstadoPedido } from '../../../core/models/pedido.model';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { finalize, filter, switchMap } from 'rxjs';

// ← ELIMINADO: RouterLink — no se usa en el template

@Component({
  selector: 'app-pedidos-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatChipsModule,
    MatProgressBarModule,
    MatTooltipModule,
    MatSelectModule,
    MatFormFieldModule,
    // ← ELIMINADO: RouterLink
  ],
  templateUrl: './pedidos-list.html',
  styleUrl: './pedidos-list.scss'
})
export class PedidosListComponent implements OnInit {
  private service = inject(PedidoService);
  private dialog  = inject(MatDialog);
  private snack   = inject(MatSnackBar);

  pedidos  = signal<PedidoResponse[]>([]);
  loading  = signal(false);
  filtro   = signal<EstadoPedido | 'TODOS'>('TODOS');

  // ← CORREGIDO: columnas alineadas exactamente con los matColumnDef del HTML
  columnas = [
    'id',
    'cliente',
    'registradoPor',  // ← NUEVO
    'comentario',     // ← NUEVO
    'costoTotal',
    'adelanto',
    'fechaEntrega',
    'estado',
    'acciones'
  ];

  estados: { valor: EstadoPedido | 'TODOS', label: string }[] = [
    { valor: 'TODOS',         label: 'Todos' },
    { valor: 'PENDIENTE',     label: 'Pendiente' },
    { valor: 'REGISTRADO',    label: 'Registrado' },
    { valor: 'PAGADO',        label: 'Pagado' },
    { valor: 'EN_PRODUCCION', label: 'En Producción' },
    { valor: 'ENTREGADO',     label: 'Entregado' },
    { valor: 'ANULADO',       label: 'Anulado' },
  ];

  transiciones: Record<string, EstadoPedido[]> = {
    'PENDIENTE':     ['REGISTRADO', 'ANULADO'],
    'REGISTRADO':    ['PAGADO', 'ANULADO'],
    'PAGADO':        ['EN_PRODUCCION'],
    'EN_PRODUCCION': ['ENTREGADO'],
    'ENTREGADO':     [],
    'ANULADO':       [],
  };

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.loading.set(true);
    const obs = this.filtro() === 'TODOS'
      ? this.service.getAll()
      : this.service.getByEstado(this.filtro() as EstadoPedido);

    obs.pipe(finalize(() => this.loading.set(false)))
      .subscribe(data => this.pedidos.set(data));
  }

  onFiltroChange(): void { this.cargar(); }

  siguientesEstados(estado: EstadoPedido): EstadoPedido[] {
    return this.transiciones[estado] ?? [];
  }

  cambiarEstado(pedido: PedidoResponse, nuevoEstado: EstadoPedido): void {
    const esAnulacion = nuevoEstado === 'ANULADO';
    this.dialog.open(ConfirmDialogComponent, {
      width: '380px',
      data: {
        titulo: esAnulacion ? 'Anular pedido' : 'Cambiar estado',
        mensaje: esAnulacion
          ? `¿Anular el pedido #${pedido.idPedido}? Se restaurará el stock.`
          : `¿Cambiar el pedido #${pedido.idPedido} a "${nuevoEstado}"?`
      }
    }).afterClosed().pipe(
      filter(Boolean),
      switchMap(() => this.service.cambiarEstado(pedido.idPedido, nuevoEstado))
    ).subscribe({
      next: () => {
        this.snack.open('Estado actualizado correctamente', 'OK', { duration: 3000 });
        this.cargar();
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