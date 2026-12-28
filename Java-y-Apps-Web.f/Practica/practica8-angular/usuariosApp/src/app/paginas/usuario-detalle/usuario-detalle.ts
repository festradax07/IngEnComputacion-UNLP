import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PERFILES, Usuario } from '../../modelos/usuario';
import { UsuarioService } from '../../servicios/usuario.service';

/**
 * e) Detalle de un usuario y f) habilitación/inhabilitación.
 * El id viene como PARÁMETRO DE RUTA (/admin/usuarios/:id) y se lee con ActivatedRoute.
 */
@Component({
  selector: 'app-usuario-detalle',
  imports: [RouterLink],
  templateUrl: './usuario-detalle.html',
  styleUrl: './usuario-detalle.css',
})
export class UsuarioDetalle implements OnInit {
  private route = inject(ActivatedRoute);
  private usuarioService = inject(UsuarioService);

  usuario = signal<Usuario | null>(null);
  error = signal('');
  mensaje = signal('');

  ngOnInit(): void {
    // Los parámetros de ruta son strings: el + lo convierte a número
    const id = +this.route.snapshot.paramMap.get('id')!;
    this.usuarioService.buscar(id).subscribe({
      next: u => this.usuario.set(u),
      error: e => this.error.set(e.status === 404 ? `No existe el usuario ${id}` : 'Error al obtener el usuario'),
    });
  }

  nombrePerfil(valor: string): string {
    return PERFILES.find(p => p.valor === valor)?.etiqueta ?? valor;
  }

  cambiarHabilitacion(): void {
    const u = this.usuario();
    if (!u) return;
    this.usuarioService.cambiarHabilitacion(u.id!, !u.habilitado).subscribe({
      next: actualizado => {
        this.usuario.set(actualizado);
        this.mensaje.set(actualizado.habilitado ? 'Usuario habilitado' : 'Usuario inhabilitado');
      },
      error: () => this.error.set('No se pudo cambiar la habilitación'),
    });
  }
}
