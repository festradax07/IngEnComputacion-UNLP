// 3.b) Modelo: una clase TypeScript con las variables de instancia del evento (todas string).
export class Evento {
  nombre: string;
  lugar: string;
  fecha: string;

  constructor(nombre: string, lugar: string, fecha: string) {
    this.nombre = nombre;
    this.lugar = lugar;
    this.fecha = fecha;
  }
}
