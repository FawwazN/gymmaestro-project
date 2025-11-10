import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { Provider } from 'react-redux';
import configureStore from 'redux-mock-store';
import Sidebar from '../../../../../src/pages/dashboard/components/Sidebar/Sidebar';
import { vi } from 'vitest';
import { describe } from 'vitest';
import { it } from 'vitest';
import { expect } from 'vitest';

const mockStore = configureStore([]);

describe('Sidebar Component', () => {
    it('renders the sidebar with the correct title', () => {
        const initialState = { auth: { role: 'admin' } };
        const store = mockStore(initialState);

        render(
            <Provider store={store}>
                <MemoryRouter>
                    <Sidebar />
                </MemoryRouter>
            </Provider>
        );

        expect(screen.getByText('Backoffice')).toBeInTheDocument();
    });

    it('renders the correct menu items based on the role', () => {
        const initialState = { auth: { role: 'admin' } };
        const store = mockStore(initialState);

        const mockMenus = [
            { name: 'Dashboard', path: '/dashboard' },
            { name: 'Users', path: '/users' },
        ];

        vi.mock('./config/sidebarMenus', () => ({
            sidebarMenus: {
                admin: mockMenus,
            },
        }));

        render(
            <Provider store={store}>
                <MemoryRouter>
                    <Sidebar />
                </MemoryRouter>
            </Provider>
        );

        mockMenus.forEach((menu) => {
            expect(screen.getByText(menu.name)).toBeInTheDocument();
        });
    });

    it('renders no menu items if the role has no menus', () => {
        const initialState = { auth: { role: 'unknownRole' } };
        const store = mockStore(initialState);

        render(
            <Provider store={store}>
                <MemoryRouter>
                    <Sidebar />
                </MemoryRouter>
            </Provider>
        );

        expect(screen.queryByRole('listitem')).not.toBeInTheDocument();
    });
});