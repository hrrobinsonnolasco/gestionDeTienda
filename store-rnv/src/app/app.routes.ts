import { Routes } from '@angular/router';
import { UsuarioListaComponent } from './features/iam/pages/gestion-user-main/gestion-user-main';
import { GestionProducts } from './features/catalog/pages/gestion-products/gestion-products';
import { TiendaComponent } from './features/catalog/pages/tienda/tienda';
import { LoginComponent } from './features/iam/pages/login/login';
import { authGuard, adminGuard, guestGuard } from './core/guards/auth.guard';
import { CarritoComponent } from './features/catalog/pages/carrito/carrito';
import { MisPedidosComponent } from './features/catalog/pages/mis-pedidos/mis-pedidos';
import { GestionPedidosComponent } from './features/catalog/pages/gestion-pedidos/gestion-pedidos';


export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent, canActivate: [guestGuard] },
  {
    path: 'usuarios',
    component: UsuarioListaComponent,
    canActivate: [authGuard, adminGuard],
  },
  {
    path: 'productos',
    component: GestionProducts,
    canActivate: [authGuard, adminGuard],
  },
  {
    path: 'tienda',
    component: TiendaComponent,
    canActivate: [authGuard],
  },
  {
    path: 'carrito',
    component: CarritoComponent,
    canActivate: [authGuard],
  },
  {
    path: 'mis-pedidos',
    component: MisPedidosComponent,
    canActivate: [authGuard],
  },
  {
    path: 'pedidos',
    component: GestionPedidosComponent,
    canActivate: [authGuard, adminGuard],
  },
];