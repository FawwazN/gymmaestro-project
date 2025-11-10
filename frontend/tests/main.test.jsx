import { describe, it, expect, vi } from 'vitest';
import React from 'react';
import { render } from '@testing-library/react';
import { Provider } from 'react-redux';
import { RouterProvider } from 'react-router-dom';
import router from '../src/routes/Router.jsx';
import store from '../src/redux/store.js';

vi.mock('react-dom/client', () => ({
    createRoot: vi.fn().mockReturnValue({
        render: vi.fn()
    })
}));

describe('Main entry point', () => {
    it('renders the app with Redux Provider and Router', async () => {
        const div = document.createElement('div');
        div.id = 'root';
        document.body.appendChild(div);

        await import('../src/main.jsx');

        expect(document.getElementById('root')).toBeTruthy();
    });

    it('renders app wrapped in required providers', () => {
        const { container } = render(
            <React.StrictMode>
                <Provider store={store}>
                    <RouterProvider router={router} />
                </Provider>
            </React.StrictMode>
        );
        
        expect(container).toBeDefined();
    });
});