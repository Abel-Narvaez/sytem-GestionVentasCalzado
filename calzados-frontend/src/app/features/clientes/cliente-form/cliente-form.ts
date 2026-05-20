import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ClienteService } from '../../../core/services/cliente.service';
import { finalize, switchMap } from 'rxjs';

@Component({
  selector: 'app-cliente-form',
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
  ],
  templateUrl: './cliente-form.html',
  styleUrl: './cliente-form.scss'
})
export class ClienteFormComponent implements OnInit {
  private fb      = inject(FormBuilder);
  private service = inject(ClienteService);
  private router  = inject(Router);
  private route   = inject(ActivatedRoute);
  private snack   = inject(MatSnackBar);

  loading  = signal(false);
  editando = signal(false);
  clienteId: number | null = null;

  form = this.fb.group({
    nombre:          ['', [Validators.required, Validators.maxLength(100)]],
    tipoDocumento:   ['', Validators.required],
    numeroDocumento: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(11)]],
    telefono:        [''],
  });

  get nombre()          { return this.form.get('nombre')!; }
  get tipoDocumento()   { return this.form.get('tipoDocumento')!; }
  get numeroDocumento() { return this.form.get('numeroDocumento')!; }

  ngOnInit(): void {
    // Escucha cambios en tipoDocumento y ajusta validadores
    this.form.get('tipoDocumento')!.valueChanges.subscribe(tipo => {
      const len = tipo === 'RUC' ? 11 : 8;
      this.form.get('numeroDocumento')!.setValidators([
        Validators.required,
        Validators.minLength(len),
        Validators.maxLength(len),
      ]);
      this.form.get('numeroDocumento')!.updateValueAndValidity();
    });

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.editando.set(true);
      this.clienteId = +id;
      this.loading.set(true);
      this.service.getById(this.clienteId).pipe(
        finalize(() => this.loading.set(false))
      ).subscribe(c => {
        this.form.patchValue({
          nombre:          c.nombre,
          tipoDocumento:   c.tipoDocumento,
          numeroDocumento: c.numeroDocumento,
          telefono:        c.telefono ?? '',
        });
      });
    }
  }

  submit(): void {
    if (this.form.invalid) return;
    this.loading.set(true);

    const req = this.form.value as any;

    const operacion = this.editando()
      ? this.service.update(this.clienteId!, req)
      : this.service.create(req);

    operacion.pipe(
      finalize(() => this.loading.set(false))
    ).subscribe({
      next: () => {
        const msg = this.editando() ? 'Cliente actualizado' : 'Cliente registrado';
        this.snack.open(msg, 'OK', { duration: 3000 });
        this.router.navigate(['/clientes']);
      }
    });
  }
}