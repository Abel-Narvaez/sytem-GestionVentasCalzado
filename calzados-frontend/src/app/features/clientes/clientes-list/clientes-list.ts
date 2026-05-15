import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { FormsModule } from '@angular/forms';
import { ClienteService } from '../../../core/services/cliente.service';
import { ClienteResponse } from '../../../core/models/cliente.model';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { finalize, switchMap, filter } from 'rxjs';

@Component({
  selector: 'app-clientes-list',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    FormsModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatFormFieldModule,
    MatChipsModule,
    MatProgressBarModule,
    MatTooltipModule,
  ],
  templateUrl: './clientes-list.html',
  styleUrl: './clientes-list.scss'
})
export class ClientesListComponent implements OnInit {
  private service = inject(ClienteService);
  private dialog  = inject(MatDialog);
  private snack   = inject(MatSnackBar);

  clientes  = signal<ClienteResponse[]>([]);
  loading   = signal(false);
  busqueda  = signal('');

  columnas  = ['nombre', 'tipoDocumento', 'numeroDocumento', 'telefono', 'estado', 'acciones'];

  clientesFiltrados = computed(() => {
    const texto = this.busqueda().toLowerCase();
    if (!texto) return this.clientes();
    return this.clientes().filter(c =>
      c.nombre.toLowerCase().includes(texto) ||
      c.numeroDocumento.includes(texto)
    );
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.service.getAll().pipe(
      finalize(() => this.loading.set(false))
    ).subscribe(data => this.clientes.set(data));
  }

  eliminar(cliente: ClienteResponse): void {
    this.dialog.open(ConfirmDialogComponent, {
      width: '380px',
      data: {
        titulo: 'Eliminar cliente',
        mensaje: `¿Estás seguro de eliminar a ${cliente.nombre}?`
      }
    }).afterClosed().pipe(
      filter(Boolean),
      switchMap(() => this.service.delete(cliente.idCliente))
    ).subscribe({
      next: () => {
        this.snack.open('Cliente eliminado correctamente', 'OK', { duration: 3000 });
        this.cargar();
      }
    });
  }
}