import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth-guard';
import { guestGuard } from './core/guards/guest-guard';
import { roleGuard } from './core/guards/role-guard';

export const routes: Routes = [
    {
        path: '',
        loadComponent: () => import('./layouts/public-layout/public-layout').then((m) => m.PublicLayout),
        children: [
            { path: '', redirectTo: 'home', pathMatch: 'full' },
            { path: 'home', loadComponent: () => import('./home/home').then((m) => m.HomeComponent) },
            { path: 'about-us', loadComponent: () => import('./about/about').then((m) => m.AboutComponent) },
            { path: 'products', loadComponent: () => import('./products/products').then((m) => m.ProductsComponent) },
            {
                path: 'products/:slug',
                loadComponent: () => import('./product-detail/product-detail').then((m) => m.ProductDetailComponent),
            },
            { path: 'industries', loadComponent: () => import('./industries/industries').then((m) => m.IndustriesComponent) },
            {
                path: 'enquiry',
                loadComponent: () => import('./features/public/pages/enquiry/enquiry').then((m) => m.Enquiry),
            },
            { path: 'contact-us', loadComponent: () => import('./contact/contact').then((m) => m.ContactComponent) },
        ],
    },

    {
        path: 'login',
        loadComponent: () => import('./features/auth/pages/login/login').then((m) => m.Login),
        canActivate: [guestGuard],
    },
    {
        path: 'register',
        loadComponent: () => import('./features/auth/pages/register/register').then((m) => m.Register),
        canActivate: [guestGuard],
    },
    {
        path: 'forgot-password',
        loadComponent: () => import('./features/auth/pages/forgot-password/forgot-password').then((m) => m.ForgotPassword),
    },
    {
        path: 'reset-password',
        loadComponent: () => import('./features/auth/pages/reset-password/reset-password').then((m) => m.ResetPassword),
    },
    {
        path: 'unauthorized',
        loadComponent: () => import('./features/auth/pages/unauthorized/unauthorized').then((m) => m.Unauthorized),
    },

    {
        path: 'customer',
        loadComponent: () => import('./layouts/customer-layout/customer-layout').then((m) => m.CustomerLayout),
        canActivate: [authGuard, roleGuard],
        data: { roles: ['CUSTOMER'] },
        children: [
            { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
            {
                path: 'dashboard',
                loadComponent: () =>
                    import('./features/customer/pages/customer-dashboard/customer-dashboard').then((m) => m.CustomerDashboard),
            },
            {
                path: 'profile',
                loadComponent: () => import('./features/customer/pages/my-profile/my-profile').then((m) => m.MyProfile),
            },
            {
                path: 'enquiries',
                loadComponent: () => import('./features/customer/pages/my-enquiries/my-enquiries').then((m) => m.MyEnquiries),
            },
            {
                path: 'quotations',
                loadComponent: () =>
                    import('./features/customer/pages/my-quotations/my-quotations').then((m) => m.MyQuotations),
            },
            {
                path: 'orders',
                loadComponent: () => import('./features/customer/pages/my-orders/my-orders').then((m) => m.MyOrders),
            },
            {
                path: 'invoices',
                loadComponent: () => import('./features/customer/pages/my-invoices/my-invoices').then((m) => m.MyInvoices),
            },
            {
                path: 'support',
                loadComponent: () =>
                    import('./features/customer/pages/support-messages/support-messages').then((m) => m.SupportMessages),
            },
        ],
    },

    {
        path: 'admin',
        loadComponent: () => import('./layouts/admin-layout/admin-layout').then((m) => m.AdminLayout),
        canActivate: [authGuard, roleGuard],
        data: { roles: ['ADMIN', 'STAFF'] },
        children: [
            { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
            {
                path: 'dashboard',
                loadComponent: () => import('./features/admin/pages/admin-dashboard/admin-dashboard').then((m) => m.AdminDashboard),
            },
            {
                path: 'customers',
                loadComponent: () =>
                    import('./features/admin/pages/customer-management/customer-management').then((m) => m.CustomerManagement),
            },
            {
                path: 'account-approvals',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN'] },
                loadComponent: () =>
                    import('./features/admin/pages/account-approvals/account-approvals').then((m) => m.AccountApprovals),
            },
            {
                path: 'enquiries',
                loadComponent: () =>
                    import('./features/admin/pages/enquiry-management/enquiry-management').then((m) => m.EnquiryManagement),
            },
            {
                path: 'quotations',
                loadComponent: () =>
                    import('./features/admin/pages/quotation-management/quotation-management').then((m) => m.QuotationManagement),
            },
            {
                path: 'orders',
                loadComponent: () => import('./features/admin/pages/order-management/order-management').then((m) => m.OrderManagement),
            },
            {
                path: 'products',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN'] },
                loadComponent: () =>
                    import('./features/admin/pages/product-management/product-management').then((m) => m.ProductManagement),
            },
            {
                path: 'invoices',
                loadComponent: () =>
                    import('./features/admin/pages/invoice-management/invoice-management').then((m) => m.InvoiceManagement),
            },
            {
                path: 'support',
                loadComponent: () =>
                    import('./features/admin/pages/support-management/support-management').then((m) => m.SupportManagement),
            },
            { path: 'reports', loadComponent: () => import('./features/admin/pages/reports/reports').then((m) => m.Reports) },
            {
                path: 'users',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN'] },
                loadComponent: () => import('./features/admin/pages/user-management/user-management').then((m) => m.UserManagement),
            },
        ],
    },

    {
        path: '**',
        loadComponent: () => import('./features/auth/pages/not-found/not-found').then((m) => m.NotFound),
    },
];
