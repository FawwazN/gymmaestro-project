import { render, screen } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import Homepage from '../../../src/pages/.mainpage/Homepage';
import { describe } from 'vitest';
import { it } from 'vitest';
import { expect } from 'vitest';

describe('Homepage', () => {
    it('renders the logo', () => {
        render(
            <BrowserRouter>
                <Homepage />
            </BrowserRouter>
        );
        const logo = screen.getByAltText('logo');
        expect(logo).toBeInTheDocument();
    });

    it('renders the welcome message', () => {
        render(
            <BrowserRouter>
                <Homepage />
            </BrowserRouter>
        );
        const message = screen.getByText('Your journey to a healthier, stronger you starts here.');
        expect(message).toBeInTheDocument();
    });

    it('renders the Login button with correct link', () => {
        render(
            <BrowserRouter>
                <Homepage />
            </BrowserRouter>
        );
        const loginButton = screen.getByRole('link', { name: 'Login' });
        expect(loginButton).toBeInTheDocument();
        expect(loginButton).toHaveAttribute('href', '/login');
    });

    it('renders the QR Code Presence button with correct link', () => {
        render(
            <BrowserRouter>
                <Homepage />
            </BrowserRouter>
        );
        const qrCodeButton = screen.getByRole('link', { name: 'QR Code Presence' });
        expect(qrCodeButton).toBeInTheDocument();
        expect(qrCodeButton).toHaveAttribute('href', '/qr-code');
    });
});