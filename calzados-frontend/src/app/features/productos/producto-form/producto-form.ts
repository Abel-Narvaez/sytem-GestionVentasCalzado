import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ProductoService } from '../../../core/services/producto.service';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-producto-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: './producto-form.html',
  styleUrl: './producto-form.scss'
})
export class ProductoFormComponent implements OnInit {
  private fb      = inject(FormBuilder);
  private service = inject(ProductoService);
  private router  = inject(Router);
  private route   = inject(ActivatedRoute);
  private snack   = inject(MatSnackBar);

  loading  = signal(false);
  editando = signal(false);
  productoId: number | null = null;

  form = this.fb.group({
    modelo:      ['', [Validators.required, Validators.maxLength(150)]],
    temporada:   ['', [Validators.required, Validators.maxLength(150)]],
    urlImagen: ['', [Validators.required]],
    precioDocena:['', [Validators.required, Validators.min(0.01)]],
    stock:       ['', [Validators.required, Validators.min(0)]],
  });

  get modelo()       { return this.form.get('modelo')!; }
  get temporada()    { return this.form.get('temporada')!; }
  get urlImagen()    { return this.form.get('urlImagen')!; }
  get precioDocena() { return this.form.get('precioDocena')!; }
  get stock()        { return this.form.get('stock')!; }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.editando.set(true);
      this.productoId = +id;
      this.loading.set(true);
      this.service.getById(this.productoId).pipe(
        finalize(() => this.loading.set(false))
      ).subscribe({
        next: p => {
          this.form.patchValue({
            modelo:       p.modelo,
            temporada:    p.temporada,
            urlImagen:    p.urlImagen ?? '',
            precioDocena: p.precioDocena as any,
            stock:        p.stock as any,
          });
        },
        error: () => {
          this.snack.open('Producto no encontrado', 'OK', { duration: 3000 });
          this.router.navigate(['/productos']);
        }
      });
    }
  }

  submit(): void {
    if (this.form.invalid) return;
    this.loading.set(true);

    const req = {
      ...this.form.value,
      precioDocena: +this.form.value.precioDocena!,
      stock:        +this.form.value.stock!,
    } as any;

    const operacion = this.editando()
      ? this.service.update(this.productoId!, req)
      : this.service.create(req);

    operacion.pipe(
      finalize(() => this.loading.set(false))
    ).subscribe({
      next: () => {
        const msg = this.editando() ? 'Producto actualizado' : 'Producto registrado';
        this.snack.open(msg, 'OK', { duration: 3000 });
        this.router.navigate(['/productos']);
      }
    });
  }
}