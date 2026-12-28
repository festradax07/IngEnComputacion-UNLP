import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/** b.ii) Home del Administrador: menú con las funcionalidades del perfil (especificación ASIS). */
@Component({
  selector: 'app-home-admin',
  imports: [RouterLink],
  templateUrl: './home-admin.html',
  styleUrl: './home-admin.css',
})
export class HomeAdmin {}
