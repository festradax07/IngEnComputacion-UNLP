import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { UpperCasePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { PERFILES, Usuario } from '../../modelos/usuario';
import { UsuarioService } from '../../servicios/usuario.service';

/**
 * d) Listado de usuarios del perfil administrador (+ f: habilitar/inhabilitar desde la tabla).
 * Etapa 1: this.usuarios = UsuarioMockService.listar();   (sincrónico, estático)
 * Etapa 2: el servicio se inyecta y los datos llegan cuando responde la API.
 */
@Component({
  selector: 'app-usuarios-listado',
  imports: [RouterLink, UpperCasePipe],
  templateUrl: './usuarios-listado.html',
  styleUrl: './usuarios-listado.css',
})
export class UsuariosListado implements OnInit {
  private usuarioService = inject(UsuarioService);

  perfiles = PERFILES;
  usuarios = signal<Usuario[]>([]);
  cargando = signal(true);
  error = signal('');
  filtro = signal<'todos' | 'pendientes'>('todos');

  // computed: se recalcula solo cuando cambian usuarios() o filtro()
  visibles = computed(() =>
    this.filtro() === 'pendientes' ? this.usuarios().filter(u => !u.habilitado) : this.usuarios());
  pendientes = computed(() => this.usuarios().filter(u => !u.habilitado).length);

  // ngOnInit (no el constructor) es el lugar para cargar datos
  ngOnInit(): void {
    this.usuarioService.listar().subscribe({
      next: lista => {
        this.usuarios.set(lista);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo obtener el listado. ¿Está corriendo la API de la Práctica 6?');
        this.cargando.set(false);
      },
    });
  }

  nombrePerfil(valor: string): string {
    return this.perfiles.find(p => p.valor === valor)?.etiqueta ?? valor;
  }

  cambiarHabilitacion(u: Usuario): void {
    this.usuarioService.cambiarHabilitacion(u.id!, !u.habilitado).subscribe({
      // Se reemplaza el usuario actualizado dentro del arreglo (update: nuevo arreglo, inmutable)
      next: actualizado => this.usuarios.update(l => l.map(x => x.id === actualizado.id ? actualizado : x)),
      error: () => this.error.set('No se pudo cambiar la habilitación'),
    });
  }
}
