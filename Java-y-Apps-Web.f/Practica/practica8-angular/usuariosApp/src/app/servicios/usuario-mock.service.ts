import { Usuario } from '../modelos/usuario';

/**
 * ETAPA 1 - Servicio "de mentira" para probar la vista sin backend.
 * Como pide el enunciado: el listado es una propiedad ESTÁTICA (variable de clase) y los
 * métodos son estáticos. No se inyecta: los componentes lo usaban así:
 *
 *     this.usuarios = UsuarioMockService.listar();
 *     UsuarioMockService.agregar(this.usuario);
 *
 * Problemas que resuelve la Etapa 2: los componentes quedan acoplados a ESTA clase
 * (no se puede cambiar por otra implementación) y los datos son sincrónicos, mientras que
 * los de un servidor llegan de forma asincrónica (Observable).
 * Hoy no lo usa ningún componente; queda como referencia de la Etapa 1.
 */
export class UsuarioMockService {
  private static ultimoId = 3;

  private static usuarios: Usuario[] = [
    { id: 1, dni: '30111222', apellido: 'Pérez', nombres: 'Ana', domicilio: 'Calle 7 N° 776, La Plata',
      genero: 'Femenino', email: 'ana.perez@unlp.edu.ar', perfil: 'ADMINISTRADOR', habilitado: true },
    { id: 2, dni: '28999888', apellido: 'Gómez', nombres: 'Carlos', domicilio: 'Calle 50 N° 120, La Plata',
      genero: 'Masculino', email: 'cgomez@csu.unlp.edu.ar', perfil: 'PERSONAL_SALUD', habilitado: true },
    { id: 3, dni: '40555666', apellido: 'Ríos', nombres: 'Lucía', domicilio: 'Montevideo 1500, Berisso',
      genero: 'Femenino', email: 'lucia.rios@gmail.com', perfil: 'REFERENTE_ORGANIZACION', habilitado: false },
  ];

  static listar(): Usuario[] {
    return [...UsuarioMockService.usuarios];
  }

  static buscar(id: number): Usuario | undefined {
    return UsuarioMockService.usuarios.find(u => u.id === id);
  }

  static agregar(usuario: Usuario): Usuario {
    const nuevo = { ...usuario, id: ++UsuarioMockService.ultimoId, habilitado: false };
    UsuarioMockService.usuarios.push(nuevo);
    return nuevo;
  }

  static cambiarHabilitacion(id: number, habilitado: boolean): void {
    const u = UsuarioMockService.buscar(id);
    if (u) u.habilitado = habilitado;
  }
}
