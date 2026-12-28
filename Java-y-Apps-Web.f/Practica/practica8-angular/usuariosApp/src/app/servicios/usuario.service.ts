import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Usuario } from '../modelos/usuario';

/**
 * ETAPA 2 - Servicio inyectable con la misma funcionalidad que UsuarioMockService, pero:
 *  a) con propiedades y métodos de INSTANCIA (no estáticos);
 *  b) los componentes lo reciben por inyección de dependencias de Angular;
 *  c) accede a los servicios REST de la Práctica 6 con HttpClient.
 *
 * providedIn: 'root' -> una única instancia (singleton) para toda la aplicación.
 * Todos los métodos devuelven Observables: la petición HTTP NO se ejecuta hasta que alguien
 * hace subscribe().
 */
@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private http = inject(HttpClient);            // equivale a constructor(private http: HttpClient)
  private url = `${environment.apiUrl}/usuarios`;

  /** GET /usuarios */
  listar(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.url);
  }

  /** GET /usuarios/{id} */
  buscar(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.url}/${id}`);
  }

  /** POST /usuarios -> 201 Created con el usuario creado (con id) en el body */
  agregar(usuario: Usuario): Observable<Usuario> {
    return this.http.post<Usuario>(this.url, usuario);
  }

  /** PATCH /usuarios/{id} {"habilitado": ...} */
  cambiarHabilitacion(id: number, habilitado: boolean): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.url}/${id}`, { habilitado });
  }
}
