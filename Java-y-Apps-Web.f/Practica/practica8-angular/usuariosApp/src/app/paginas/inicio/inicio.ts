import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/** b) Pantalla inicial: enlaces a Nuevo usuario y a la home de cada perfil. */
@Component({
  selector: 'app-inicio',
  imports: [RouterLink],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css',
})
export class Inicio {
  perfiles = [
    { ruta: '/admin', nombre: 'Administrador', descripcion: 'Gestión de usuarios, campañas, barrios y organizaciones.' },
    { ruta: '/salud', nombre: 'Personal de Salud', descripcion: 'Mapas con filtros y reportes.' },
    { ruta: '/referente', nombre: 'Referente de Organización Social', descripcion: 'Pedido y consulta de reportes.' },
  ];
}
