import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDividerModule } from '@angular/material/divider';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { UsuarioService, UsuarioResponse, RegisterRequest } from '../../core/services/usuario.service';
import { AuthService } from '../../core/services/auth.service';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog/confirm-dialog.component';
import { finalize, filter, switchMap } from 'rxjs';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatDividerModule,
    MatTableModule,
    MatTooltipModule,
    MatProgressBarModule,
  ],
  templateUrl: './usuarios.html',
  styleUrl: './usuarios.scss'
})
export class UsuariosComponent implements OnInit {
  private fb      = inject(FormBuilder);
  private service = inject(UsuarioService);
  private auth    = inject(AuthService);
  private snack   = inject(MatSnackBar);
  private dialog  = inject(MatDialog);

  usuarios     = signal<UsuarioResponse[]>([]);
  loading      = signal(false);
  loadingForm  = signal(false);
  mostrarPass  = signal(false);
  mostrarPassCambio = signal(false);
  usuarioEditando = signal<UsuarioResponse | null>(null);

  columnas = ['username', 'role', 'acciones'];

  // Formulario nuevo usuario
  formNuevo = this.fb.group({
    username: ['', [Validators.required, Validators.minLength(3)]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    role:     ['', Validators.required],
  });

  // Formulario cambiar contraseña
  formPassword = this.fb.group({
    passwordNueva:  ['', [Validators.required, Validators.minLength(6)]],
    passwordConfirm:['', [Validators.required, Validators.minLength(6)]],
  });

  get username()        { return this.formNuevo.get('username')!; }
  get password()        { return this.formNuevo.get('password')!; }
  get role()            { return this.formNuevo.get('role')!; }
  get passwordNueva()   { return this.formPassword.get('passwordNueva')!; }
  get passwordConfirm() { return this.formPassword.get('passwordConfirm')!; }

  usuarioActual = '';

  ngOnInit(): void {
    this.usuarioActual = this.auth.username();
    this.cargar();
  }

  cargar(): void {
    this.loading.set(true);
    this.service.getAll().pipe(
      finalize(() => this.loading.set(false))
    ).subscribe(data => this.usuarios.set(data));
  }

  registrarUsuario(): void {
    if (this.formNuevo.invalid) return;
    this.loadingForm.set(true);

    this.service.registrar(this.formNuevo.value as RegisterRequest).pipe(
      finalize(() => this.loadingForm.set(false))
    ).subscribe({
      next: () => {
        this.snack.open('Usuario creado correctamente', 'OK', { duration: 3000 });
        this.formNuevo.reset();
        this.cargar();
      }
    });
  }

  editarPassword(usuario: UsuarioResponse): void {
    this.usuarioEditando.set(usuario);
    this.formPassword.reset();
  }

  cancelarEdicion(): void {
    this.usuarioEditando.set(null);
    this.formPassword.reset();
  }

  guardarPassword(): void {
    const nueva   = this.formPassword.value.passwordNueva;
    const confirm = this.formPassword.value.passwordConfirm;

    if (nueva !== confirm) {
      this.snack.open('Las contraseñas no coinciden', 'OK', { duration: 3000 });
      return;
    }
    if (this.formPassword.invalid) return;

    this.loadingForm.set(true);
    this.service.cambiarPassword(this.usuarioEditando()!.id, nueva!).pipe(
      finalize(() => this.loadingForm.set(false))
    ).subscribe({
      next: () => {
        this.snack.open('Contraseña actualizada correctamente', 'OK', { duration: 3000 });
        this.cancelarEdicion();
      }
    });
  }

  eliminar(usuario: UsuarioResponse): void {
    if (usuario.username === this.usuarioActual) {
      this.snack.open('No puedes eliminar tu propio usuario', 'OK', { duration: 3000 });
      return;
    }
    this.dialog.open(ConfirmDialogComponent, {
      width: '380px',
      data: {
        titulo: 'Eliminar usuario',
        mensaje: `¿Eliminar al usuario "${usuario.username}"?`
      }
    }).afterClosed().pipe(
      filter(Boolean),
      switchMap(() => this.service.eliminar(usuario.id))
    ).subscribe({
      next: () => {
        this.snack.open('Usuario eliminado', 'OK', { duration: 3000 });
        this.cargar();
      }
    });
  }
}