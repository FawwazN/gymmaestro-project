import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import Router from '../../src/routes/Router';
import { RouterProvider } from 'react-router-dom';

vi.mock('../../src/pages/login/LoginPage', () => ({
    default: () => <div>Login Page</div>
}));

vi.mock('../../src/pages/.mainpage/Homepage', () => ({
    default: () => <div>Home Page</div>
}));

vi.mock('../../src/pages/dashboard/DashboardLayout', () => ({
    default: () => <div>Dashboard Layout</div>
}));

describe('Router', () => {
    it('should render homepage at root path', () => {
        render(<RouterProvider router={Router} />);
        expect(screen.getByText('Home Page')).toBeInTheDocument();
    });

    it('should render login page at /login path', async () => {
        window.history.pushState({}, '', '/login');
        render(<RouterProvider router={Router} />);
        expect(screen.getByText('Login Page')).toBeInTheDocument();
    });

    it('should render dashboard layout when authenticated', async () => {
        vi.mock('../routes/ProtectedRoute', () => ({
            default: ({ children }) => children
        }));
        
        window.history.pushState({}, '', '/dashboard');
        render(<RouterProvider router={Router} />);
        expect(screen.getByText('Dashboard Layout')).toBeInTheDocument();
    });
});