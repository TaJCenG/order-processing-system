import { Routes } from '@angular/router';
import { LoginComponent } from './auth/login.component';
import { CreateOrderComponent } from './order/create-order.component';
import { OrderDashboardComponent } from './order/order-dashboard.component';
import { AuthGuard } from './shared/auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'create', component: CreateOrderComponent, canActivate: [AuthGuard] },
  { path: 'dashboard', component: OrderDashboardComponent, canActivate: [AuthGuard] },
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: '**', redirectTo: '/dashboard' }
];