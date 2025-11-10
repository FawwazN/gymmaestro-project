import { render, screen, fireEvent } from '@testing-library/react';
import { vi } from 'vitest';
import { MemoryRouter } from 'react-router-dom';
import LoginForm from '../../../src/pages/login/LoginForm';
import { describe } from 'vitest';
import { afterEach } from 'vitest';
import { expect } from 'vitest';
import { it } from 'vitest';

describe('LoginForm', () => {
    const mockOnLogin = vi.fn();

    const renderComponent = (props = {}) => {
        render(
            <MemoryRouter>
                <LoginForm onLogin={mockOnLogin} {...props} />
            </MemoryRouter>
        );
    };

    afterEach(() => {
        vi.clearAllMocks();
    });

    it('renders the login form correctly', () => {
        renderComponent();
        expect(screen.getByText(/login/i)).toBeInTheDocument();
        expect(screen.getByPlaceholderText(/enter your email/i)).toBeInTheDocument();
        expect(screen.getByPlaceholderText(/enter password/i)).toBeInTheDocument();
        expect(screen.getByRole('button', { name: /login/i })).toBeInTheDocument();
    });

    it('displays an error message when error prop is provided', () => {
        const errorMessage = 'Invalid credentials';
        renderComponent({ error: errorMessage });
        expect(screen.getByText(errorMessage)).toBeInTheDocument();
    });

    it('calls onLogin with email and password when form is submitted', () => {
        renderComponent();
        const emailInput = screen.getByPlaceholderText(/enter your email/i);
        const passwordInput = screen.getByPlaceholderText(/enter password/i);
        const submitButton = screen.getByRole('button', { name: /login/i });

        fireEvent.change(emailInput, { target: { value: 'test@example.com' } });
        fireEvent.change(passwordInput, { target: { value: 'password123' } });
        fireEvent.click(submitButton);

        expect(mockOnLogin).toHaveBeenCalledWith('test@example.com', 'password123');
    });

    it('toggles password visibility when the eye icon is clicked', () => {
        renderComponent();
        const passwordInput = screen.getByPlaceholderText(/enter password/i);
        const toggleButton = screen.getByRole('button', { tabIndex: -1 });

        expect(passwordInput).toHaveAttribute('type', 'password');

        fireEvent.click(toggleButton);
        expect(passwordInput).toHaveAttribute('type', 'text');

        fireEvent.click(toggleButton);
        expect(passwordInput).toHaveAttribute('type', 'password');
    });

    it('disables the submit button when loading is true', () => {
        renderComponent({ loading: true });
        const submitButton = screen.getByRole('button', { name: /logging in.../i });
        expect(submitButton).toBeDisabled();
    });

    it('navigates to forgot password page when "Forgot Password?" is clicked', () => {
        const mockNavigate = vi.fn();
        vi.mock('react-router', () => ({
            useNavigate: () => mockNavigate,
        }));

        renderComponent();
        const forgotPasswordLink = screen.getByText(/forgot password\?/i);
        fireEvent.click(forgotPasswordLink);

        expect(mockNavigate).toHaveBeenCalledWith('/forgot-password');
    });
});