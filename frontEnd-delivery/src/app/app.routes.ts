import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { Sacola } from './pages/sacola/sacola';

export const routes: Routes = [
  { path: '' , component: Home, pathMatch:'full'},
  { path: 'sacola', component: Sacola}
];
