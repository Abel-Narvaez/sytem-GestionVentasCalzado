import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormArray, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDividerModule } from '@angular/material/divider';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ClienteService } from '../../../core/services/cliente.service';
import { ProductoService } from '../../../core/services/producto.service';
import { PedidoService } from '../../../core/services/pedido.service';
import { ClienteResponse } from '../../../core/models/cliente.model';
import { ProductoResponse } from '../../../core/models/producto.model';
import { finalize } from 'rxjs';

interface ItemResumen {
  idProducto: number;
  cantidadDocenas: number;
  subtotal: number;
  modelo: string;
}

@Component({
  selector: 'app-pedido-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatDividerModule,
  ],
  templateUrl: './pedido-form.html',
  styleUrl: './pedido-form.scss'
})
export class PedidoFormComponent implements OnInit {
  private fb             = inject(FormBuilder);
  private clienteService = inject(ClienteService);
  private productoService= inject(ProductoService);
  private pedidoService  = inject(PedidoService);
  private router         = inject(Router);
  private snack          = inject(MatSnackBar);

  clientes  = signal<ClienteResponse[]>([]);
  productos = signal<ProductoResponse[]>([]);
  loading   = signal(false);
  hoy       = new Date();

  costoTotal     = signal(0);
  adelantoMinimo = signal(0);
  saldo          = signal(0);
  esClienteNuevo = signal(false);
  itemsResumen   = signal<ItemResumen[]>([]);

  form = this.fb.group({
    clienteId:           [null as number | null, Validators.required],
    fechaEntregaPactada: [null as Date | null,   Validators.required],
    adelantoPago:        [null as number | null, [Validators.required, Validators.min(0)]],
    comentario:          [''],   // ← NUEVO: sin validadores porque es opcional
    items: this.fb.array([])
  });

  get items()       { return this.form.get('items') as FormArray; }
  get clienteId()   { return this.form.get('clienteId')!; }
  get adelantoPago(){ return this.form.get('adelantoPago')!; }

  getSubtotal(index: number): number {
    const ctrl       = this.items.at(index);
    const idProducto = ctrl?.get('idProducto')?.value;
    const cantidad   = +ctrl?.get('cantidadDocenas')?.value || 0;
    if (!idProducto || cantidad <= 0) return 0;
    const producto = this.productos().find(p => +p.idProducto === +idProducto);
    return producto ? producto.precioDocena * cantidad : 0;
  }

  ngOnInit(): void {
    this.clienteService.getAll().subscribe(c => this.clientes.set(c));
    this.productoService.getAll().subscribe(p => this.productos.set(p));
    this.agregarItem();
  }

  recalcular(): void {
    const prods   = this.productos();
    const resumen: ItemResumen[] = [];
    let total = 0;

    for (let i = 0; i < this.items.length; i++) {
      const ctrl       = this.items.at(i);
      const idProducto = ctrl.get('idProducto')?.value;
      const cantidad   = +ctrl.get('cantidadDocenas')?.value || 0;
      const producto   = idProducto != null ? prods.find(p => +p.idProducto === +idProducto) : undefined;
      const subtotal   = producto && cantidad > 0 ? producto.precioDocena * cantidad : 0;
      total += subtotal;
      resumen.push({
        idProducto:      idProducto != null ? +idProducto : 0,
        cantidadDocenas: cantidad,
        subtotal,
        modelo:          producto?.modelo ?? ''
      });
    }

    this.itemsResumen.set([...resumen]);
    this.costoTotal.set(total);

    const clienteId = this.form.value.clienteId;
    const cliente   = this.clientes().find(c => c.idCliente === clienteId);
    const esNuevo   = cliente?.esNuevo ?? false;
    this.esClienteNuevo.set(esNuevo);
    this.adelantoMinimo.set(esNuevo ? total * 0.5 : 0);

    const adelanto = +(this.form.value.adelantoPago ?? 0);
    this.saldo.set(total - adelanto);
  }

  agregarItem(): void {
    this.items.push(this.fb.group({
      idProducto:      [null as number | null, Validators.required],
      cantidadDocenas: [1, [Validators.required, Validators.min(1)]],
    }));
    this.recalcular();
  }

  quitarItem(i: number): void {
    if (this.items.length > 1) {
      this.items.removeAt(i);
      this.recalcular();
    }
  }

  limpiar(): void {
    this.form.reset();
    while (this.items.length > 0) this.items.removeAt(0);
    this.agregarItem();
    this.costoTotal.set(0);
    this.adelantoMinimo.set(0);
    this.saldo.set(0);
    this.esClienteNuevo.set(false);
    this.itemsResumen.set([]);
  }

  stockDisponible(idProducto: number): number {
    return this.productos().find(p => p.idProducto === idProducto)?.stock ?? 0;
  }

  submit(): void {
    if (this.form.invalid) return;

    // Validación de duplicados
    const ids = this.items.value.map((i: any) => i.idProducto);
    const hayDuplicados = new Set(ids).size !== ids.length;
    if (hayDuplicados) {
      this.snack.open(
        'Hay productos duplicados. Combine las cantidades en un único ítem.',
        'OK',
        { duration: 4000 }
      );
      return;
    }

    const adelanto = +(this.form.value.adelantoPago ?? 0);
    if (adelanto < this.adelantoMinimo()) {
      this.snack.open(
        `El adelanto mínimo es S/. ${this.adelantoMinimo().toFixed(2)}`,
        'OK', { duration: 4000 }
      );
      return;
    }

    this.loading.set(true);
    const fecha = this.form.value.fechaEntregaPactada as Date;

    const req = {
      clienteId:           this.form.value.clienteId!,
      adelantoPago:        adelanto,
      fechaEntregaPactada: fecha.toISOString().slice(0, 19),
      comentario:          this.form.value.comentario || undefined, // ← NUEVO: undefined si vacío para que el backend lo guarde como null
      items: this.items.value.map((i: any) => ({
        idProducto:      +i.idProducto,
        cantidadDocenas: +i.cantidadDocenas,
      }))
    };

    this.pedidoService.create(req).pipe(
      finalize(() => this.loading.set(false))
    ).subscribe({
      next: () => {
        this.snack.open('Pedido registrado correctamente', 'OK', { duration: 3000 });
        this.router.navigate(['/pedidos']);
      }
    });
  }
}