import { Component, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Usuario } from '../../modelos/usuario';
import { UsuarioService } from '../../servicios/usuario.service';

/**
 * c) Formulario de registración (template-driven: FormsModule + ngModel).
 * Etapa 1 hacía: UsuarioMockService.agregar(this.usuario)
 * Etapa 2: el servicio se INYECTA y la respuesta llega asincrónicamente (subscribe).
 */
@Component({
  selector: 'app-registro',
  imports: [FormsModule, RouterLink],
  templateUrl: './registro.html',
  styleUrl: './registro.css',
})
export class Registro {
  private usuarioService = inject(UsuarioService);

  generos = ['Femenino', 'Masculino', 'No binario', 'Prefiero no decirlo'];
  usuario: Usuario = this.vacio();

  // Signals: la app es zoneless, así que lo que cambia dentro de un subscribe tiene que ser
  // un signal para que Angular se entere y vuelva a dibujar.
  creado = signal<Usuario | null>(null);
  error = signal('');
  enviando = signal(false);

  registrar(form: NgForm): void {
    if (form.invalid) return;
    this.enviando.set(true);
    this.error.set('');
    this.usuarioService.agregar(this.usuario).subscribe({
      next: u => {
        this.creado.set(u);
        this.usuario = this.vacio();
        form.resetForm(this.usuario);
        this.enviando.set(false);
      },
      // La API responde {"error": "..."} con 400/409; status 0 = no hubo respuesta (servidor caído o CORS)
      error: e => {
        this.error.set(e.status === 0 ? 'No se pudo conectar con el servidor' : (e.error?.error ?? 'Error al registrar'));
        this.enviando.set(false);
      },
    });
  }

  private vacio(): Usuario {
    return { dni: '', apellido: '', nombres: '', domicilio: '', genero: '', email: '',
             perfil: 'REFERENTE_ORGANIZACION', habilitado: false };
  }
}
