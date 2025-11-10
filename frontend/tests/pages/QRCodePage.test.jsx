import { render, screen } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import QRCodePage from '../../src/pages/QRCodePage';
import { describe } from 'vitest';
import { test } from 'vitest';
import { expect } from 'vitest';

describe('QRCodePage', () => {
    test('renders the page title', () => {
        render(
            <BrowserRouter>
                <QRCodePage />
            </BrowserRouter>
        );
        const titleElement = screen.getByText(/Scan to Mark Presence/i);
        expect(titleElement).toBeInTheDocument();
    });

    test('renders the QR code', () => {
        render(
            <BrowserRouter>
                <QRCodePage />
            </BrowserRouter>
        );
        const qrCodeElement = screen.getByRole('img');
        expect(qrCodeElement).toBeInTheDocument();
    });

    test('renders the presence status text', () => {
        render(
            <BrowserRouter>
                <QRCodePage />
            </BrowserRouter>
        );
        const presenceText = screen.getByText(/Presence QR Active/i);
        expect(presenceText).toBeInTheDocument();
    });

    test('renders the back to homepage link', () => {
        render(
            <BrowserRouter>
                <QRCodePage />
            </BrowserRouter>
        );
        const linkElement = screen.getByRole('link', { name: /Back to Homepage/i });
        expect(linkElement).toBeInTheDocument();
        expect(linkElement).toHaveAttribute('href', '/');
    });
});