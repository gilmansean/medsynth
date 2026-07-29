import {render, screen} from '@testing-library/react';
import {beforeEach, describe, expect, it, vi} from 'vitest';
import DashboardOverview from './DashboardOverview';

const useStatsSummary = vi.fn();

vi.mock('../hooks/useStatsSummaryHook', () => ({
    useStatsSummary: () => useStatsSummary(),
}));

vi.mock('../components/GenderDonutChart', () => ({
    default: ({female = 0, male = 0}: { female?: number; male?: number }) => (
        <div aria-label="gender chart">{female + male} charted patients</div>
    ),
}));

describe('DashboardOverview', () => {
    beforeEach(() => {
        useStatsSummary.mockReset();
    });

    it('renders the backend summary', () => {
        useStatsSummary.mockReturnValue({
            data: {
                totalCount: 4,
                averageAge: 32.5,
                genderDistribution: {female: 3, male: 1},
            },
            isLoading: false,
            isError: false,
            error: null,
            refetch: vi.fn(),
        });

        render(<DashboardOverview/>);

        expect(screen.getByText('4')).toBeInTheDocument();
        expect(screen.getByText('4 charted patients')).toBeInTheDocument();
    });

    it('renders an API error', () => {
        useStatsSummary.mockReturnValue({
            isLoading: false,
            isError: true,
            error: new Error('backend unavailable'),
            refetch: vi.fn(),
        });

        render(<DashboardOverview/>);

        expect(screen.getByText(/backend unavailable/)).toBeInTheDocument();
    });
});
