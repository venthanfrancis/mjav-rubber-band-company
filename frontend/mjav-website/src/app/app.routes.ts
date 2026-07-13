import { Routes } from '@angular/router';
import { HomeComponent } from './home/home';
import { AboutComponent } from './about/about';
import { ProductsComponent } from './products/products';
import { ProductDetailComponent } from './product-detail/product-detail';
import { IndustriesComponent } from './industries/industries';
import { QualityComponent } from './quality/quality';
import { ContactComponent } from './contact/contact';

import { Enquiry } from './features/public/pages/enquiry/enquiry';

import { Login } from './features/auth/pages/login/login';
import { Unauthorized } from './features/auth/pages/unauthorized/unauthorized';
import { NotFound } from './features/auth/pages/not-found/not-found';

import { CustomerDashboard } from './features/customer/pages/customer-dashboard/customer-dashboard';
import { MyProfile } from './features/customer/pages/my-profile/my-profile';
import { MyEnquiries } from './features/customer/pages/my-enquiries/my-enquiries';
import { MyQuotations } from './features/customer/pages/my-quotations/my-quotations';
import { MyOrders } from './features/customer/pages/my-orders/my-orders';
import { MyInvoices } from './features/customer/pages/my-invoices/my-invoices';
import { SupportMessages } from './features/customer/pages/support-messages/support-messages';

import { AdminDashboard } from './features/admin/pages/admin-dashboard/admin-dashboard';
import { CustomerManagement } from './features/admin/pages/customer-management/customer-management';
import { EnquiryManagement } from './features/admin/pages/enquiry-management/enquiry-management';
import { QuotationManagement } from './features/admin/pages/quotation-management/quotation-management';
import { OrderManagement } from './features/admin/pages/order-management/order-management';
import { ProductManagement } from './features/admin/pages/product-management/product-management';
import { InvoiceManagement } from './features/admin/pages/invoice-management/invoice-management';
import { SupportManagement } from './features/admin/pages/support-management/support-management';
import { Reports } from './features/admin/pages/reports/reports';
import { UserManagement } from './features/admin/pages/user-management/user-management';

import { authGuard } from './core/guards/auth-guard';
import { guestGuard } from './core/guards/guest-guard';
import { roleGuard } from './core/guards/role-guard';

import { PublicLayout } from './layouts/public-layout/public-layout';
import { CustomerLayout } from './layouts/customer-layout/customer-layout';
import { AdminLayout } from './layouts/admin-layout/admin-layout';

export const routes: Routes = [
    {
        path: '',
        component: PublicLayout,
        children: [
            { path: '', redirectTo: 'home', pathMatch: 'full' },
            { path: 'home', component: HomeComponent },
            { path: 'about-us', component: AboutComponent },
            { path: 'products', component: ProductsComponent },
            { path: 'products/:slug', component: ProductDetailComponent },
            { path: 'industries', component: IndustriesComponent },
            { path: 'quality', component: QualityComponent },
            { path: 'enquiry', component: Enquiry },
            { path: 'contact-us', component: ContactComponent },
        ],
    },

    {
        path: 'login',
        component: Login,
        canActivate: [guestGuard],
    },
    {
        path: 'unauthorized',
        component: Unauthorized,
    },

    {
        path: 'customer',
        component: CustomerLayout,
        canActivate: [authGuard, roleGuard],
        data: { roles: ['CUSTOMER'] },
        children: [
            { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
            { path: 'dashboard', component: CustomerDashboard },
            { path: 'profile', component: MyProfile },
            { path: 'enquiries', component: MyEnquiries },
            { path: 'quotations', component: MyQuotations },
            { path: 'orders', component: MyOrders },
            { path: 'invoices', component: MyInvoices },
            { path: 'support', component: SupportMessages },
        ],
    },

    {
        path: 'admin',
        component: AdminLayout,
        canActivate: [authGuard, roleGuard],
        data: { roles: ['ADMIN', 'STAFF'] },
        children: [
            { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
            { path: 'dashboard', component: AdminDashboard },
            { path: 'customers', component: CustomerManagement },
            { path: 'enquiries', component: EnquiryManagement },
            { path: 'quotations', component: QuotationManagement },
            { path: 'orders', component: OrderManagement },
            { path: 'products', component: ProductManagement },
            { path: 'invoices', component: InvoiceManagement },
            { path: 'support', component: SupportManagement },
            { path: 'reports', component: Reports },
            { path: 'users', component: UserManagement },
        ],
    },

    {
        path: '**',
        component: NotFound,
    },
];
