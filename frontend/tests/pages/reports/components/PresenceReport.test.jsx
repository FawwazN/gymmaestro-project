import { render, screen } from '@testing-library/react';
import { Provider } from 'react-redux';
import configureStore from 'redux-mock-store';
import PresenceReport from '../../../../src/pages/reports/components/PresenceReport';
import { describe } from 'vitest';
import { it } from 'vitest';
import { expect } from 'vitest';
import { beforeEach } from 'vitest';

const mockStore = configureStore([]);

describe('PresenceReport Component', () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            reports: {
                presences: [
                    { name: 'John Doe', presenceDate: '2023-03-01T10:00:00Z' },
                    { name: 'Jane Smith', presenceDate: '2023-03-02T12:00:00Z' },
                ],
            },
        });
    });

    it('renders the Presence Report heading', () => {
        render(
            <Provider store={store}>
                <PresenceReport />
            </Provider>
        );

        const heading = screen.getByText(/Presence Report/i);
        expect(heading).toBeInTheDocument();
    });

    it('renders the table with presence data', () => {
        render(
            <Provider store={store}>
                <PresenceReport />
            </Provider>
        );

        const rows = screen.getAllByRole('row');
        expect(rows).toHaveLength(3);

        expect(screen.getByText('John Doe')).toBeInTheDocument();
        expect(screen.getByText('Jane Smith')).toBeInTheDocument();
        expect(screen.getByText(new Date('2023-03-01T10:00:00Z').toLocaleString())).toBeInTheDocument();
        expect(screen.getByText(new Date('2023-03-02T12:00:00Z').toLocaleString())).toBeInTheDocument();
    });
});