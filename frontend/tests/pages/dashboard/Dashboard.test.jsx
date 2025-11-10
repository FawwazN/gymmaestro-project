import { render, screen } from '@testing-library/react';
import { Provider } from 'react-redux';
import configureStore from 'redux-mock-store';
import Dashboard from '../../../src/pages/dashboard/Dashboard';
import { describe } from 'vitest';
import { beforeEach } from 'vitest';
import { it } from 'vitest';
import { expect } from 'vitest';

const mockStore = configureStore([]);

describe('Dashboard Component', () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            auth: {
                role: 'ADMIN',
            },
        });
    });

    it('renders the admin welcome message when role is ADMIN', () => {
        render(
            <Provider store={store}>
                <Dashboard />
            </Provider>
        );

        expect(screen.getByText('Welcome, Admin!')).toBeInTheDocument();
    });

    it('renders the cashier welcome message when role is CASHIER', () => {
        store = mockStore({
            auth: {
                role: 'CASHIER',
            },
        });

        render(
            <Provider store={store}>
                <Dashboard />
            </Provider>
        );

        expect(screen.getByText('Welcome, Cashier!')).toBeInTheDocument();
    });

    it('renders the default welcome message when role is undefined', () => {
        store = mockStore({
            auth: {
                role: undefined,
            },
        });

        render(
            <Provider store={store}>
                <Dashboard />
            </Provider>
        );

        expect(screen.getByText('Welcome to the Dashboard!')).toBeInTheDocument();
    });

    it('renders the LogoutButton component', () => {
        render(
            <Provider store={store}>
                <Dashboard />
            </Provider>
        );

        expect(screen.getByRole('button', { name: /logout/i })).toBeInTheDocument();
    });
});