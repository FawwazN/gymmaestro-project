import { render, screen } from '@testing-library/react';
import { Provider } from 'react-redux';
import configureStore from 'redux-mock-store';
import FinanceReport from '../../../../src/pages/reports/components/FinanceReport';
import { describe } from 'vitest';
import { beforeEach } from 'vitest';
import { it } from 'vitest';
import { expect } from 'vitest';

const mockStore = configureStore([]);

describe('FinanceReport Component', () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            reports: {
                finances: [
                    {
                        transactionId: '1',
                        memberName: 'John Doe',
                        transactionType: 'Membership',
                        originalAmount: 100000,
                        discountAmount: 10,
                        finalAmount: 90000,
                        paymentMethod: 'Credit Card',
                        date: '2023-10-01T10:00:00Z',
                    },
                    {
                        transactionId: '2',
                        memberName: 'Jane Smith',
                        transactionType: 'Personal Training',
                        originalAmount: 200000,
                        discountAmount: null,
                        finalAmount: 200000,
                        paymentMethod: 'Cash',
                        date: '2023-10-02T15:30:00Z',
                    },
                ],
            },
        });
    });

    it('renders the Finance Report title', () => {
        render(
            <Provider store={store}>
                <FinanceReport />
            </Provider>
        );

        expect(screen.getByText('Finance Report')).toBeInTheDocument();
    });

    it('renders the table headers correctly', () => {
        render(
            <Provider store={store}>
                <FinanceReport />
            </Provider>
        );

        const headers = ['ID', 'Member', 'Type', 'Original', 'Discount (%)', 'Final', 'Payment', 'Date'];
        headers.forEach((header) => {
            expect(screen.getByText(header)).toBeInTheDocument();
        });
    });

    it('renders the finance data correctly', () => {
        render(
            <Provider store={store}>
                <FinanceReport />
            </Provider>
        );

        expect(screen.getByText('1')).toBeInTheDocument();
        expect(screen.getByText('John Doe')).toBeInTheDocument();
        expect(screen.getByText('Membership')).toBeInTheDocument();
        expect(screen.getByText('Rp 100.000,00')).toBeInTheDocument();
        expect(screen.getByText('10')).toBeInTheDocument();
        expect(screen.getByText('Rp 90.000,00')).toBeInTheDocument();
        expect(screen.getByText('Credit Card')).toBeInTheDocument();
        expect(screen.getByText(new Date('2023-10-01T10:00:00Z').toLocaleString())).toBeInTheDocument();

        expect(screen.getByText('2')).toBeInTheDocument();
        expect(screen.getByText('Jane Smith')).toBeInTheDocument();
        expect(screen.getByText('Personal Training')).toBeInTheDocument();
        expect(screen.getByText('Rp 200.000,00')).toBeInTheDocument();
        expect(screen.getByText('-')).toBeInTheDocument();
        expect(screen.getByText('Rp 200.000,00')).toBeInTheDocument();
        expect(screen.getByText('Cash')).toBeInTheDocument();
        expect(screen.getByText(new Date('2023-10-02T15:30:00Z').toLocaleString())).toBeInTheDocument();
    });
});