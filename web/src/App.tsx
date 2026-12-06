/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

import {BrowserRouter, Navigate, Outlet, Route, Routes} from 'react-router-dom';
import ThemeProvider from '@/core/theme/ThemeProvider';
import {Loading, ToastProvider} from '@/core/ui';
import {useAuth} from '@/features/auth/presentation/useAuth';
import LoginPage from '@/features/auth/presentation/pages/LoginPage';
import RegisterPage from '@/features/auth/presentation/pages/RegisterPage';
import ForgotPasswordPage from '@/features/auth/presentation/pages/ForgotPasswordPage';
import ConfirmRegistrationPage from '@/features/auth/presentation/pages/ConfirmRegistrationPage';
import DashboardPage from '@/features/dashboard/presentation/pages/DashboardPage';
import CreateOrderPage from '@/features/orders/presentation/pages/CreateOrderPage';
import OrderHistoryPage from '@/features/orders/presentation/pages/OrderHistoryPage';
import ReportsPage from '@/features/reports/presentation/pages/ReportsPage';
import CustomersPage from '@/features/customers/presentation/pages/CustomersPage';
import ServicesPage from '@/features/services/presentation/pages/ServicesPage';
import MachinesPage from '@/features/machines/presentation/pages/MachinesPage';
import PromotionsPage from '@/features/promotions/presentation/pages/PromotionsPage';
import StaffPage from '@/features/staff/presentation/pages/StaffPage';
import StaffSettingsPage from '@/features/staff/presentation/pages/StaffSettingsPage';
import TenantSettingsPage from '@/features/tenant/presentation/pages/TenantSettingsPage';
import Sidebar from '@/shared/components/Sidebar';
import Topbar from '@/shared/components/Topbar';
import {AuthProvider} from "@/features/auth/presentation/AuthContextProvider";
import NotificationProvider from '@/features/notifications/presentation/NotificationProvider';

function ProtectedLayout() {
  const {isAuthenticated, isLoading} = useAuth();

  if (isLoading) {
    return (
        <div style={{height: '100vh', display: 'grid', placeItems: 'center'}}>
          <Loading label="Loading…"/>
        </div>
    );
  }

  if (!isAuthenticated) return <Navigate to="/login" replace/>;

  return (
      <NotificationProvider>
        <div className="app-shell">
          <Sidebar/>
          <main className="app-main">
            <Topbar/>
            <div className="app-content">
              <Outlet/>
            </div>
          </main>
        </div>
      </NotificationProvider>
  );
}

function AuthLayout() {
  const {isAuthenticated, isLoading} = useAuth();

  if (isLoading) {
    return (
        <div style={{height: '100vh', display: 'grid', placeItems: 'center'}}>
          <Loading label="Loading…"/>
        </div>
    );
  }

  if (isAuthenticated) return <Navigate to="/dashboard" replace/>;

  return <Outlet/>;
}

export default function App() {
  return (
      <ThemeProvider>
        <ToastProvider>
          <AuthProvider>
            <BrowserRouter>
              <Routes>
                <Route path="/confirm-registration" element={<ConfirmRegistrationPage/>}/>

                <Route element={<AuthLayout/>}>
                  <Route path="/login" element={<LoginPage/>}/>
                  <Route path="/register" element={<RegisterPage/>}/>
                  <Route path="/forgot-password" element={<ForgotPasswordPage/>}/>
                </Route>

                <Route element={<ProtectedLayout/>}>
                  <Route index element={<Navigate to="/dashboard" replace/>}/>
                  <Route path="/dashboard" element={<DashboardPage/>}/>
                  <Route path="/orders/new" element={<CreateOrderPage/>}/>
                  <Route path="/orders/history" element={<OrderHistoryPage/>}/>
                  <Route path="/customers" element={<CustomersPage/>}/>
                  <Route path="/services" element={<ServicesPage/>}/>
                  <Route path="/machines" element={<MachinesPage/>}/>
                  <Route path="/promotions" element={<PromotionsPage/>}/>
                  <Route path="/staff" element={<StaffPage/>}/>
                  <Route path="/settings" element={<StaffSettingsPage/>}/>
                  <Route path="/tenant-settings" element={<TenantSettingsPage/>}/>
                  <Route path="/reports" element={<ReportsPage/>}/>
                  <Route path="*" element={<Navigate to="/dashboard" replace/>}/>
                </Route>
              </Routes>
            </BrowserRouter>
          </AuthProvider>
        </ToastProvider>
      </ThemeProvider>
  );
}
