import type { FC, ReactNode } from 'react';
import { Routes, Route, Navigate, useLocation } from 'react-router-dom';
import { useApp } from '../context/AppContext';

// Customer Pages
import { HomePage } from '../pages/customer/HomePage';
import { RestaurantsPage } from '../pages/customer/RestaurantsPage';
import { RestaurantDetailPage } from '../pages/customer/RestaurantDetailPage';
import { CartPage } from '../pages/customer/CartPage';
import { CheckoutPage } from '../pages/customer/CheckoutPage';
import { PaymentPage } from '../pages/customer/PaymentPage';
import { PaymentSuccessPage } from '../pages/customer/PaymentSuccessPage';
import { PaymentFailedPage } from '../pages/customer/PaymentFailedPage';
import { OrdersPage } from '../pages/customer/OrdersPage';
import { OrderDetailPage } from '../pages/customer/OrderDetailPage';
import { OrderTrackingPage } from '../pages/customer/OrderTrackingPage';
import { InvoicePage } from '../pages/customer/InvoicePage';
import { ProfilePage } from '../pages/customer/ProfilePage';

// Auth Pages
import { LoginPage } from '../pages/auth/LoginPage';
import { RegisterPage } from '../pages/auth/RegisterPage';
import { RestaurantLoginPage } from '../pages/auth/RestaurantLoginPage';
import { RestaurantRegisterPage } from '../pages/auth/RestaurantRegisterPage';
import { AdminLoginPage } from '../pages/auth/AdminLoginPage';

// Restaurant Owner Pages
import { RestaurantOrdersPage } from '../pages/restaurant/RestaurantOrdersPage';
import { RestaurantMenuPage } from '../pages/restaurant/RestaurantMenuPage';
import { RestaurantCategoriesPage } from '../pages/restaurant/RestaurantCategoriesPage';
import { RestaurantProfilePage } from '../pages/restaurant/RestaurantProfilePage';
import { RestaurantOnboardingPage } from '../pages/restaurant/RestaurantOnboardingPage';

// Admin Pages
import { AdminRestaurantsPage } from '../pages/admin/AdminRestaurantsPage';
import { AdminCategoriesPage } from '../pages/admin/AdminCategoriesPage';

// Simple Protected Route wrapper for Authenticated Customers
const CustomerProtectedRoute: FC<{ children: ReactNode }> = ({ children }) => {
  const { isAuthenticated } = useApp();
  const location = useLocation();

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  }

  return <>{children}</>;
};

// Protected Route for Restaurant Owners
const RestaurantProtectedRoute: FC<{ children: ReactNode }> = ({ children }) => {
  const { user } = useApp();
  const location = useLocation();

  if (!user || user.role !== 'RESTAURANT_OWNER') {
    return <Navigate to="/restaurant/login" state={{ from: location.pathname }} replace />;
  }

  return <>{children}</>;
};

// Protected Route for Admins
const AdminProtectedRoute: FC<{ children: ReactNode }> = ({ children }) => {
  const { user } = useApp();
  const location = useLocation();

  if (!user || user.role !== 'ADMIN') {
    return <Navigate to="/admin/login" state={{ from: location.pathname }} replace />;
  }

  return <>{children}</>;
};

export const AppRoutes: FC = () => {
  return (
    <Routes>
      {/* Public Customer Routes (Guests can browse without authentication) */}
      <Route path="/" element={<HomePage />} />
      <Route path="/restaurants" element={<RestaurantsPage />} />
      <Route path="/restaurants/:restaurantGuid" element={<RestaurantDetailPage />} />

      {/* Protected Customer Routes (Requires login) */}
      <Route
        path="/cart"
        element={
          <CustomerProtectedRoute>
            <CartPage />
          </CustomerProtectedRoute>
        }
      />
      <Route
        path="/checkout"
        element={
          <CustomerProtectedRoute>
            <CheckoutPage />
          </CustomerProtectedRoute>
        }
      />
      <Route
        path="/payment"
        element={
          <CustomerProtectedRoute>
            <PaymentPage />
          </CustomerProtectedRoute>
        }
      />
      <Route
        path="/payment/success"
        element={
          <CustomerProtectedRoute>
            <PaymentSuccessPage />
          </CustomerProtectedRoute>
        }
      />
      <Route
        path="/payment/failed"
        element={
          <CustomerProtectedRoute>
            <PaymentFailedPage />
          </CustomerProtectedRoute>
        }
      />
      <Route
        path="/orders"
        element={
          <CustomerProtectedRoute>
            <OrdersPage />
          </CustomerProtectedRoute>
        }
      />
      <Route
        path="/orders/:orderGuid"
        element={
          <CustomerProtectedRoute>
            <OrderDetailPage />
          </CustomerProtectedRoute>
        }
      />
      <Route
        path="/tracking/:orderGuid"
        element={
          <CustomerProtectedRoute>
            <OrderTrackingPage />
          </CustomerProtectedRoute>
        }
      />
      <Route
        path="/invoice/:orderGuid"
        element={
          <CustomerProtectedRoute>
            <InvoicePage />
          </CustomerProtectedRoute>
        }
      />
      <Route
        path="/profile"
        element={
          <CustomerProtectedRoute>
            <ProfilePage />
          </CustomerProtectedRoute>
        }
      />

      {/* Customer Auth */}
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      {/* Restaurant Owner Auth & Protected Dashboard */}
      <Route path="/restaurant/login" element={<RestaurantLoginPage />} />
      <Route path="/restaurant/register" element={<RestaurantRegisterPage />} />
      <Route
        path="/restaurant/onboarding"
        element={
          <RestaurantProtectedRoute>
            <RestaurantOnboardingPage />
          </RestaurantProtectedRoute>
        }
      />
      <Route
        path="/restaurant"
        element={<Navigate to="/restaurant/orders" replace />}
      />
      <Route
        path="/restaurant/orders"
        element={
          <RestaurantProtectedRoute>
            <RestaurantOrdersPage />
          </RestaurantProtectedRoute>
        }
      />
      <Route
        path="/restaurant/menu"
        element={
          <RestaurantProtectedRoute>
            <RestaurantMenuPage />
          </RestaurantProtectedRoute>
        }
      />
      <Route
        path="/restaurant/categories"
        element={
          <RestaurantProtectedRoute>
            <RestaurantCategoriesPage />
          </RestaurantProtectedRoute>
        }
      />
      <Route
        path="/restaurant/profile"
        element={
          <RestaurantProtectedRoute>
            <RestaurantProfilePage />
          </RestaurantProtectedRoute>
        }
      />

      {/* Admin Auth & Protected Routes */}
      <Route path="/admin/login" element={<AdminLoginPage />} />
      <Route path="/admin" element={<Navigate to="/admin/restaurants" replace />} />
      <Route path="/admin/dashboard" element={<Navigate to="/admin/restaurants" replace />} />
      <Route
        path="/admin/restaurants"
        element={
          <AdminProtectedRoute>
            <AdminRestaurantsPage />
          </AdminProtectedRoute>
        }
      />
      <Route
        path="/admin/categories"
        element={
          <AdminProtectedRoute>
            <AdminCategoriesPage />
          </AdminProtectedRoute>
        }
      />

      {/* Fallback Catch-all */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
};
