import { Component, HostListener } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../core/services/auth';

@Component({
  selector: 'app-header',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './header.html',
  styleUrl: './header.css'
})
export class HeaderComponent {
  protected isMenuOpen = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) { }

  @HostListener('window:scroll')
  protected onWindowScroll(): void {
    if (this.isMenuOpen) {
      this.closeMenu();
    }
  }

  protected toggleMenu(): void {
    this.isMenuOpen = !this.isMenuOpen;
  }

  protected closeMenu(): void {
    this.isMenuOpen = false;
  }

  protected isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }

  protected isCustomer(): boolean {
    return this.authService.getUserRole() === 'CUSTOMER';
  }

  protected isAdminOrStaff(): boolean {
    const role = this.authService.getUserRole();
    return role === 'ADMIN' || role === 'STAFF';
  }

  protected logout(): void {
    this.authService.logout();
    this.closeMenu();
    this.router.navigateByUrl('/login');
  }
}
