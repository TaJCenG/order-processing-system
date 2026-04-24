import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { OrderService } from './order.service';

@Component({
  selector: 'app-create-order',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './create-order.component.html'
})
export class CreateOrderComponent {
  order = {
    transactionId: '',
    customerId: '',
    amount: null,
    currency: 'USD',
    items: ''
  };
  loading = false;
  successMessage = '';
  errorMessage = '';
  createdOrder: any = null;

  constructor(private orderService: OrderService) {}

  onSubmit(): void {
    this.loading = true;
    this.successMessage = '';
    this.errorMessage = '';
    this.createdOrder = null;

    this.orderService.createOrder(this.order).subscribe({
      next: (res) => {
        if (res.success) {
          this.successMessage = 'Order created successfully!';
          this.createdOrder = res.data;
          this.order = { transactionId: '', customerId: '', amount: null, currency: 'USD', items: '' };
        } else {
          this.errorMessage = res.message;
        }
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to create order';
        this.loading = false;
      }
    });
  }
}