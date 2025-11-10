import { render, screen, fireEvent } from '@testing-library/react';
import { Provider } from 'react-redux';
import configureStore from 'redux-mock-store';
import ReportPage from '../../../src/pages/reports/ReportPage';
import { vi } from 'vitest';
import { describe } from 'vitest';
import { beforeEach } from 'vitest';
import { test } from 'vitest';
import { expect } from 'vitest';

const mockStore = configureStore([]);
const mockDispatch = vi.fn();

vi.mock('react-redux', () => ({
    ...vi.importActual('react-redux'),
    useDispatch: () => mockDispatch,
}));

describe('ReportPage', () => {
    let store;

    beforeEach(() => {
        store = mockStore({
        });
        mockDispatch.mockClear();
    });

    test('renders Report Dashboard title', () => {
        render(
            <Provider store={store}>
                <ReportPage />
            </Provider>
        );

        expect(screen.getByText('Report Dashboard')).toBeInTheDocument();
    });

    test('dispatches fetchReports on mount', () => {
        render(
            <Provider store={store}>
                <ReportPage />
            </Provider>
        );

        expect(mockDispatch).toHaveBeenCalledWith(expect.any(Function));
    });

    test('renders ScheduleReport when schedule tab is clicked', () => {
        render(
            <Provider store={store}>
                <ReportPage />
            </Provider>
        );

        const scheduleButton = screen.getByText('Schedule Report');
        fireEvent.click(scheduleButton);

        expect(screen.getByText('Schedule Report')).toHaveClass('bg-blue-600 text-white');
    });

    test('renders PresenceReport when presence tab is clicked', () => {
        render(
            <Provider store={store}>
                <ReportPage />
            </Provider>
        );

        const presenceButton = screen.getByText('Presence Report');
        fireEvent.click(presenceButton);

        expect(screen.getByText('Presence Report')).toHaveClass('bg-blue-600 text-white');
    });

    test('renders FinanceReport when finance tab is clicked', () => {
        render(
            <Provider store={store}>
                <ReportPage />
            </Provider>
        );

        const financeButton = screen.getByText('Finance Report');
        fireEvent.click(financeButton);

        expect(screen.getByText('Finance Report')).toHaveClass('bg-blue-600 text-white');
    });
});