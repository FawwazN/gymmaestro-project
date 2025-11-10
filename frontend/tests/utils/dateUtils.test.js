import { describe, it, expect, vi } from 'vitest';
import { getDaysInWeek } from '../../src/utils/dateUtils';

describe('getDaysInWeek', () => {
    it('should return array of 7 days', () => {
        const days = getDaysInWeek();
        expect(days).toHaveLength(7);
    });

    it('should return days starting from Monday for current week', () => {
        const mockDate = new Date('2024-01-07');
        vi.setSystemTime(mockDate);

        const expectedDays = [
            'Monday',
            'Tuesday', 
            'Wednesday',
            'Thursday',
            'Friday',
            'Saturday',
            'Sunday'
        ];

        const days = getDaysInWeek();
        expect(days).toEqual(expectedDays);

        vi.useRealTimers();
    });

    it('should return correct days for next week when offset is 1', () => {
        const mockDate = new Date('2024-01-07');
        vi.setSystemTime(mockDate);

        const days = getDaysInWeek(1);
        expect(days[0]).toBe('Monday');
        expect(days[6]).toBe('Sunday');

        vi.useRealTimers();
    });

    it('should return correct days for previous week when offset is -1', () => {
        const mockDate = new Date('2024-01-07');
        vi.setSystemTime(mockDate);

        const days = getDaysInWeek(-1);
        expect(days[0]).toBe('Monday');
        expect(days[6]).toBe('Sunday');

        vi.useRealTimers();
    });
});