import { render, screen } from '@testing-library/react';
import { Provider } from 'react-redux';
import configureStore from 'redux-mock-store';
import ScheduleReport from '../../../../src/pages/reports/components/ScheduleReport';
import { describe } from 'vitest';
import { beforeEach } from 'vitest';
import { it } from 'vitest';
import { expect } from 'vitest';

const mockStore = configureStore([]);

describe('ScheduleReport Component', () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            reports: {
                schedules: [
                    {
                        id: 1,
                        member_name: 'John Doe',
                        trainer_name: 'Jane Smith',
                        id_session: 'Yoga',
                        day: 'Monday',
                        startTime: '10:00 AM',
                        endTime: '11:00 AM',
                        status: 'Completed',
                    },
                ],
            },
        });
    });

    it('renders the Schedule Report title', () => {
        render(
            <Provider store={store}>
                <ScheduleReport />
            </Provider>
        );

        expect(screen.getByText('Schedule Report')).toBeInTheDocument();
    });

    it('renders the DownloadReports button with correct type', () => {
        render(
            <Provider store={store}>
                <ScheduleReport />
            </Provider>
        );

        const downloadButton = screen.getByText('Download');
        expect(downloadButton).toBeInTheDocument();
    });

    it('renders the schedule table with correct data', () => {
        render(
            <Provider store={store}>
                <ScheduleReport />
            </Provider>
        );

        expect(screen.getByText('John Doe')).toBeInTheDocument();
        expect(screen.getByText('Jane Smith')).toBeInTheDocument();
        expect(screen.getByText('Yoga')).toBeInTheDocument();
        expect(screen.getByText('Monday')).toBeInTheDocument();
        expect(screen.getByText('10:00 AM')).toBeInTheDocument();
        expect(screen.getByText('11:00 AM')).toBeInTheDocument();
        expect(screen.getByText('Completed')).toBeInTheDocument();
    });
});