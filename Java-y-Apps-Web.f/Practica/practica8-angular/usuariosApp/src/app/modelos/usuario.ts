// Modelo del usuario: mismos campos que el JSON que devuelve la API REST de la P6.
// Es una interface (no una clase) porque solo describe la forma de los datos que llegan por HTTP.
export type Perfil = 'ADMINISTRADOR' | 'PERSONAL_SALUD' | 'REFERENTE_ORGANIZACION';

export const PERFILES: { valor: Perfil; etiqueta: string }[] = [
  { valor: 'ADMINISTRADOR', etiqueta: 'Administrador' },
  { valor: 'PERSONAL_SALUD', etiqueta: 'Personal de Salud' },
  { valor: 'REFERENTE_ORGANIZACION', etiqueta: 'Referente de Organización Social' },
];

export interface Usuario {
  id?: number;            // opcional: lo asigna el servidor al crear
  dni: string;
  apellido: string;
  nombres: string;
  domicilio: string;
  genero: string;
  email: string;
  perfil: Perfil;
  habilitado: boolean;
}
