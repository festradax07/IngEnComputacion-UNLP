import { Component } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Evento } from '../modelos/evento';

@Component({
  selector: 'app-eventos',        // es el tag que se usa en app.html: <app-eventos>
  imports: [DatePipe],            // componente standalone: importa lo que usa su template
  templateUrl: './eventos.html',
  styleUrl: './eventos.css',
})
export class Eventos {
  // 3.d) Las fechas están en formato MM/DD/YYYY (el que entiende new Date() de JavaScript):
  // '02/10/2025' es el 10 de febrero (Cosquín Rock), no el 2 de octubre.
  eventos: Evento[] = [
    { nombre: 'Cosquín Rock', lugar: 'Aeroclub Santa María de Punilla', fecha: '02/10/2025' },
    { nombre: 'Arctic Monkeys en Argentina', lugar: 'Hipódromo de San Isidro', fecha: '03/30/2025' },
    { nombre: 'Lollapalooza Argentina', lugar: 'Hipódromo de San Isidro', fecha: '04/05/2025' },
    { nombre: 'Iron Maiden en Argentina', lugar: 'Estadio Vélez Sársfield', fecha: '10/12/2025' },
  ];
}
