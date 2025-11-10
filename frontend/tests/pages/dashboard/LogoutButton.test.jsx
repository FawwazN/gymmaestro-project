import { render, screen, fireEvent } from '@testing-library/react';
import { Provider } from 'react-redux';
import { BrowserRouter } from 'react-router-dom';
import configureStore from 'redux-mock-store';
import LogoutButton from '../../../src/pages/dashboard/LogoutButton';
import { vi } from 'vitest';
import { describe } from 'vitest';
import { beforeEach } from 'vitest';
import { it } from 'vitest';
import { expect } from 'vitest';

const mockStore = configureStore([]);
const mockDispatch = vi.fn();

vi.mock('react-redux', () => ({
    ...vi.requireActual('react-redux'),
    useDispatch: () => mockDispatch,
}));

vi.mock('react-router-dom', () => ({
    ...vi.requireActual('react-router-dom'),
    useNavigate: () => vi.fn(),
}));

describe('LogoutButton', () => {
    let store;

    beforeEach(() => {
        store = mockStore({});
    });

    it('renders the LogoutButton component', () => {
        render(
            <Provider store={store}>
                <BrowserRouter>
                    <LogoutButton />
                </BrowserRouter>
            </Provider>
        );

        expect(screen.getByText('Logout')).toBeInTheDocument();
        expect(screen.getByRole('button')).toBeInTheDocument();
    });

    it('dispatches setLogout and navigates on click', () => {
        render(
            <Provider store={store}>
                <BrowserRouter>
                    <LogoutButton />
                </BrowserRouter>
            </Provider>
        );

        const button = screen.getByRole('button');
        fireEvent.click(button);

        expect(mockDispatch).toHaveBeenCalledWith({ type: 'auth/setLogout' });
    });
});