import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { Provider } from 'react-redux';
import configureStore from 'redux-mock-store';
import thunk from 'redux-thunk';
import ScheduleGrid from '../../../src/pages/schedule/SchedulePage';
import { describe } from 'vitest';
import { it } from 'vitest';
import { expect } from 'vitest';
import { vi } from 'vitest';
import { beforeEach } from 'vitest';

const mockStore = configureStore([thunk]);

describe('ScheduleGrid', () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            sessions: {
                items: [
                    { id: 1, startTime: '06:00', endTime: '07:00', price: 10000 },
                    { id: 2, startTime: '08:00', endTime: '09:00', price: 15000 },
                ],
                loading: false,
            },
            schedules: {
                items: [
                    { id: 1, id_session: 1, day: 'Monday', member_name: 'John', trainer_name: 'Doe', status: 'Approved' },
                ],
                loading: false,
            },
        });
    });

    it('renders the schedule grid with sessions and days', () => {
        render(
            <Provider store={store}>
                <ScheduleGrid />
            </Provider>
        );

        expect(screen.getByText('Schedule Grid')).toBeInTheDocument();
        expect(screen.getByText('06:00 - 07:00')).toBeInTheDocument();
        expect(screen.getByText('08:00 - 09:00')).toBeInTheDocument();
        expect(screen.getByText('Monday')).toBeInTheDocument();
    });

    it('handles adding a new session', async () => {
        render(
            <Provider store={store}>
                <ScheduleGrid />
            </Provider>
        );

        fireEvent.click(screen.getByText('Add Session'));

        expect(screen.getByText('Add New Session')).toBeInTheDocument();

        fireEvent.change(screen.getByLabelText('Start Time'), { target: { value: '10:00' } });
        fireEvent.change(screen.getByLabelText('End Time'), { target: { value: '11:00' } });
        fireEvent.change(screen.getByLabelText('Price'), { target: { value: '20000' } });

        fireEvent.click(screen.getByText('Create'));

        await waitFor(() => {
            expect(store.getActions()).toContainEqual(expect.objectContaining({ type: 'createSession/fulfilled' }));
        });
    });

    it('handles editing an existing session', async () => {
        render(
            <Provider store={store}>
                <ScheduleGrid />
            </Provider>
        );

        fireEvent.click(screen.getAllByText('Edit')[0]);

        expect(screen.getByText('Edit Session')).toBeInTheDocument();

        fireEvent.change(screen.getByLabelText('Price'), { target: { value: '12000' } });

        fireEvent.click(screen.getByText('Update'));

        await waitFor(() => {
            expect(store.getActions()).toContainEqual(expect.objectContaining({ type: 'updateSession/fulfilled' }));
        });
    });

    it('handles deleting a session', async () => {
        window.confirm = vi.fn(() => true);

        render(
            <Provider store={store}>
                <ScheduleGrid />
            </Provider>
        );

        fireEvent.click(screen.getAllByText('Delete')[0]);

        await waitFor(() => {
            expect(store.getActions()).toContainEqual(expect.objectContaining({ type: 'deleteSession/fulfilled' }));
        });
    });

    it('displays loading state when sessions or schedules are loading', () => {
        store = mockStore({
            sessions: { items: [], loading: true },
            schedules: { items: [], loading: true },
        });

        render(
            <Provider store={store}>
                <ScheduleGrid />
            </Provider>
        );

        expect(screen.getByText('Loading...')).toBeInTheDocument();
    });
});