import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { OrderService } from './order.service';
import { Order } from '../shared/models/order.model';
import { Subscription, interval } from 'rxjs';
import { switchMap } from 'rxjs/operators';

@Component({
  selector: 'app-order-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './order-dashboard.component.html'
})
export class OrderDashboardComponent implements OnInit, OnDestroy {
  orders: Order[] = [];
  loading = false;
  errorMessage = '';
  private pollingSubscription!: Subscription; // definite assignment assertion

  constructor(private orderService: OrderService) {}

  ngOnInit(): void {
    this.loadOrders();
    this.pollingSubscription = interval(5000)
      .pipe(switchMap(() => this.orderService.getAllOrders()))
      .subscribe({
        next: (res) => {
          if (res.success) {
            this.orders = res.data;
          }
        },
        error: (err) => {
          console.error('Polling error', err);
        }
      });
  }

  loadOrders(): void {
    this.loading = true;
    this.orderService.getAllOrders().subscribe({
      next: (res) => {
        if (res.success) {
          this.orders = res.data;
        } else {
          this.errorMessage = res.message;
        }
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = 'Failed to load orders';
        this.loading = false;
      }
    });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'SUCCESS': return 'badge bg-success';
      case 'FAILED': return 'badge bg-danger';
      default: return 'badge bg-warning text-dark';
    }
  }

  ngOnDestroy(): void {
    if (this.pollingSubscription) {
      this.pollingSubscription.unsubscribe();
    }
  }
}