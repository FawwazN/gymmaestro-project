import { describe, it, expect, vi } from 'vitest';
import { render } from '@testing-library/react';
import { Provider } from 'react-redux';
import { BrowserRouter } from 'react-router-dom';
import ProtectedRoute from '../../src/routes/ProtectedRoute';
import { configureStore } from '@reduxjs/toolkit';
import authReducer from '../../src/redux/slices/authSlice';

describe('ProtectedRoute', () => {
    const mockStore = (state) => {
        return configureStore({
            reducer: {
                auth: authReducer
            },
            preloadedState: {
                auth: state
            }
        });
    };

    it('redirects to login when user is not logged in', () => {
        const store = mockStore({ isLoggedIn: false });
        const { container } = render(
            <Provider store={store}>
                <BrowserRouter>
                    <ProtectedRoute>
                        <div>Protected Content</div>
                    </ProtectedRoute>
                </BrowserRouter>
            </Provider>
        );
        expect(container.innerHTML).not.toContain('Protected Content');
    });

    it('shows children when user is logged in', () => {
        const store = mockStore({ isLoggedIn: true });
        const { container } = render(
            <Provider store={store}>
                <BrowserRouter>
                    <ProtectedRoute>
                        <div>Protected Content</div>
                    </ProtectedRoute>
                </BrowserRouter>
            </Provider>
        );
        expect(container.innerHTML).toContain('Protected Content');
    });

    it('redirects to dashboard when role doesnt match', () => {
        const store = mockStore({ isLoggedIn: true, role: 'user' });
        const { container } = render(
            <Provider store={store}>
                <BrowserRouter>
                    <ProtectedRoute role="admin">
                        <div>Admin Content</div>
                    </ProtectedRoute>
                </BrowserRouter>
            </Provider>
        );
        expect(container.innerHTML).not.toContain('Admin Content');
    });
});