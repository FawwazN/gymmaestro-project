import { describe, it, expect } from 'vitest';
import store from '../../src/redux/store';

describe('Redux Store', () => {
    it('should initialize with all required reducers', () => {
        const state = store.getState();
        
        expect(state).toHaveProperty('auth');
        expect(state).toHaveProperty('users');
        expect(state).toHaveProperty('sessions');
        expect(state).toHaveProperty('promos');
        expect(state).toHaveProperty('trainers');
        expect(state).toHaveProperty('members');
        expect(state).toHaveProperty('schedules');
        expect(state).toHaveProperty('reports');
        expect(state).toHaveProperty('transactions');
        expect(state).toHaveProperty('reservations');
    });

    it('should have the correct initial state structure', () => {
        const state = store.getState();
        
        expect(typeof state).toBe('object');
        expect(Object.keys(state)).toHaveLength(10);
    });
});