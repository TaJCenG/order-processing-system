import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html'
})
export class LoginComponent {
  username = '';
  password = '';
  errorMessage = '';
  loading = false;

  constructor(private authService: AuthService, private router: Router) {}

  onSubmit(): void {
    this.loading = true;
    this.errorMessage = '';
    this.authService.login({ username: this.username, password: this.password })
      .subscribe({
        next: (res) => {
          if (res.success && res.data.token) {
            localStorage.setItem('token', res.data.token);
            this.router.navigate(['/dashboard']);
          } else {
            this.errorMessage = res.message || 'Login failed';
          }
          this.loading = false;
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Server error';
          this.loading = false;
        }
      });
  }
}