import { Routes } from '@angular/router';
import { Inicio } from './paginas/inicio/inicio';
import { Registro } from './paginas/registro/registro';
import { HomeAdmin } from './paginas/home-admin/home-admin';
import { HomeSalud } from './paginas/home-salud/home-salud';
import { HomeReferente } from './paginas/home-referente/home-referente';
import { UsuariosListado } from './paginas/usuarios-listado/usuarios-listado';
import { UsuarioDetalle } from './paginas/usuario-detalle/usuario-detalle';

// El router usa "first-match wins": las rutas más específicas antes, el comodín ** al final.
export const routes: Routes = [
  { path: '', component: Inicio },
  { path: 'registro', component: Registro },                 // b.i) Nuevo usuario
  { path: 'admin', component: HomeAdmin },                    // b.ii) Home de cada perfil
  { path: 'admin/usuarios', component: UsuariosListado },     // d) listado
  { path: 'admin/usuarios/:id', component: UsuarioDetalle },  // e) detalle (+ f habilitación)
  { path: 'salud', component: HomeSalud },
  { path: 'referente', component: HomeReferente },
  { path: '**', redirectTo: '' },
];
