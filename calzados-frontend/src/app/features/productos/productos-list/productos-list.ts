import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatChipsModule } from '@angular/material/chips';
import { ProductoService } from '../../../core/services/producto.service';
import { ProductoResponse } from '../../../core/models/producto.model';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { finalize, filter, switchMap } from 'rxjs';

@Component({
  selector: 'app-productos-list',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatFormFieldModule,
    MatProgressBarModule,
    MatTooltipModule,
    MatDialogModule,
    MatChipsModule,
  ],
  templateUrl: './productos-list.html',
  styleUrl: './productos-list.scss'
})
export class ProductosListComponent implements OnInit {
  private service = inject(ProductoService);
  private dialog  = inject(MatDialog);
  private snack   = inject(MatSnackBar);

  productos = signal<ProductoResponse[]>([]);
  loading   = signal(false);
  busqueda  = signal('');

  productosFiltrados = computed(() => {
    const texto = this.busqueda().toLowerCase();
    if (!texto) return this.productos();
    return this.productos().filter(p =>
      p.modelo.toLowerCase().includes(texto) ||
      p.temporada.toLowerCase().includes(texto)
    );
  });

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.loading.set(true);
    this.service.getAll().pipe(
      finalize(() => this.loading.set(false))
    ).subscribe(data => this.productos.set(data));
  }

  eliminar(producto: ProductoResponse): void {
    this.dialog.open(ConfirmDialogComponent, {
      width: '380px',
      data: {
        titulo: 'Eliminar producto',
        mensaje: `¿Eliminar el modelo "${producto.modelo}"?`
      }
    }).afterClosed().pipe(
      filter(Boolean),
      switchMap(() => this.service.delete(producto.idProducto))
    ).subscribe({
      next: () => {
        this.snack.open('Producto eliminado', 'OK', { duration: 3000 });
        this.cargar();
      }
    });
  }
}