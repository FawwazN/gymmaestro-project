import { render, screen, fireEvent } from '@testing-library/react';
import { Provider } from 'react-redux';
import { BrowserRouter } from 'react-router-dom';
import configureStore from 'redux-mock-store';
import LoginPage from '../../../src/pages/login/LoginPage';
import { loginUser, checkTokenValidity } from '../../../src/redux/slices/authSlice';
import { vi } from 'vitest';
import { describe } from 'vitest';
import { beforeEach } from 'vitest';
import { it } from 'vitest';
import { expect } from 'vitest';

vi.mock('../../../src/redux/slices/authSlice', () => ({
    loginUser: vi.fn(),
    checkTokenValidity: vi.fn(),
}));

const mockStore = configureStore([]);

describe('LoginPage', () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            auth: {
                isLoggedIn: false,
                error: null,
                loading: false,
            },
        });
        store.dispatch = vi.fn();
    });

    it('should render the login form', () => {
        render(
            <Provider store={store}>
                <BrowserRouter>
                    <LoginPage />
                </BrowserRouter>
            </Provider>
        );

        expect(screen.getByText(/Back to Homepage/i)).toBeInTheDocument();
        expect(screen.getByRole('button', { name: /Login/i })).toBeInTheDocument();
    });

    it('should dispatch checkTokenValidity on mount', () => {
        render(
            <Provider store={store}>
                <BrowserRouter>
                    <LoginPage />
                </BrowserRouter>
            </Provider>
        );

        expect(store.dispatch).toHaveBeenCalledWith(checkTokenValidity());
    });

    it('should dispatch loginUser when login form is submitted', () => {
        render(
            <Provider store={store}>
                <BrowserRouter>
                    <LoginPage />
                </BrowserRouter>
            </Provider>
        );

        const emailInput = screen.getByPlaceholderText(/Email/i);
        const passwordInput = screen.getByPlaceholderText(/Password/i);
        const loginButton = screen.getByRole('button', { name: /Login/i });

        fireEvent.change(emailInput, { target: { value: 'test@example.com' } });
        fireEvent.change(passwordInput, { target: { value: 'password123' } });
        fireEvent.click(loginButton);

        expect(store.dispatch).toHaveBeenCalledWith(
            loginUser({ email: 'test@example.com', password: 'password123' })
        );
    });

    it('should navigate to dashboard if user is logged in', () => {
        store = mockStore({
            auth: {
                isLoggedIn: true,
                error: null,
                loading: false,
            },
        });

        render(
            <Provider store={store}>
                <BrowserRouter>
                    <LoginPage />
                </BrowserRouter>
            </Provider>
        );

        expect(screen.queryByText(/Back to Homepage/i)).not.toBeInTheDocument();
    });
});