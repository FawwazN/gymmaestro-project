import { render } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import DashboardLayout from '../../../src/pages/dashboard/DashboardLayout';
import Sidebar from '../../../src/pages/dashboard/components/Sidebar/Sidebar';
import { vi } from 'vitest';
import { describe } from 'vitest';
import { it } from 'vitest';
import { expect } from 'vitest';

vi.mock('../../../src/pages/dashboard/components/Sidebar/Sidebar', () => ({
    __esModule: true,
    default: vi.fn(() => <div data-testid="sidebar-mock">Sidebar</div>),
}));

describe('DashboardLayout', () => {
    it('renders the layout with Sidebar and Outlet', () => {
        const { getByTestId } = render(
            <MemoryRouter>
                <DashboardLayout />
            </MemoryRouter>
        );

        expect(getByTestId('sidebar-mock')).toBeInTheDocument();

        const mainElement = getByTestId('main-container');
        expect(mainElement).toBeInTheDocument();
    });
});