import { createBrowserRouter } from 'react-router-dom';
import LoginPage from '../pages/login/LoginPage';
import DashboardLayout from '../pages/dashboard/DashboardLayout';
import Dashboard from '../pages/dashboard/Dashboard';
import ProtectedRoute from '../routes/ProtectedRoute';
import DynamicPlaceholder from '../pages/DynamicPlaceholder';
import UserPage from '../pages/users/UserPage';
import PromoPage from '../pages/promo/PromoPage';
import SchedulePage from '../pages/schedule/SchedulePage';
import QRCodePage from '../pages/QRCodePage';
import ReportPage from '../pages/reports/ReportPage';
import TransactionPage from '../pages/transaction/TransactionPage';
import ForgotPassword from '../pages/login/password/ForgotPassword';
import ReservationPage from '../pages/reservation/ReservationPage';
import ReservationForm from '../pages/reservation/ReservationForm';
import Homepage from '../pages/.mainpage/Homepage';

const Router = createBrowserRouter([
    {
        path: '/',
        element: <Homepage />
    },
    {
        path: '/login',
        element: <LoginPage />
    },
    {
        path: '/forgot-password',
        element: <ForgotPassword />
    },
    {
        path: '/qr-code',
        element: <QRCodePage/>
    },
    {
        path: '/dashboard',
        element: (
            <ProtectedRoute>
                <DashboardLayout />
            </ProtectedRoute>
        ),
        children: [
            { index: true, element: <Dashboard /> },
            { path: 'user', element: <UserPage /> },
            { path: 'reports', element: <ReportPage /> },
            { path: 'transactions', element: <TransactionPage /> },
            { path: 'schedule', element: <SchedulePage /> },
            { path: 'promo', element: <PromoPage /> },
            { path: 'reservation', element: <ReservationPage /> },
            { path: 'create-reservation', element: <ReservationForm /> },
        ],
    },
]);

export default Router;
