import { Component } from '@angular/core';
import { Eventos } from './eventos/eventos';
import { Calculadora } from './calculadora/calculadora';

// Componente raíz: se monta en el <app-root> de index.html (ver main.ts)
@Component({
  selector: 'app-root',
  imports: [Eventos, Calculadora],   // para poder usar <app-eventos> y <app-calculadora>
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {}
