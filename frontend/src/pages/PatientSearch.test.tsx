import {fireEvent, render, screen} from '@testing-library/react';
import {MemoryRouter} from 'react-router-dom';
import {beforeEach, describe, expect, it, vi} from 'vitest';
import PatientSearch from './PatientSearch';

const usePatients = vi.fn();

vi.mock('../hooks/usePatientsHook', () => ({
    usePatients: (filters: unknown) => usePatients(filters),
}));

describe('PatientSearch', () => {
    beforeEach(() => {
        usePatients.mockReset();
        usePatients.mockReturnValue({
            data: {
                items: [
                    {
                        id: 'p1',
                        firstName: 'Ada',
                        lastName: 'Lovelace',
                        age: 36,
                        gender: 'female',
                    },
                ],
                totalElements: 1,
                totalPages: 1,
            },
            isLoading: false,
            isError: false,
            error: null,
            isFetching: false,
        });
    });

    it('renders a patient using the backend name fields', () => {
        render(
            <MemoryRouter>
                <PatientSearch/>
            </MemoryRouter>,
        );

        expect(screen.getByText('Ada Lovelace')).toBeInTheDocument();
        expect(screen.getByRole('link', {name: 'View'})).toHaveAttribute(
            'href',
            '/patient/p1',
        );
    });

    it('applies camel-case API filters when searching', () => {
        render(
            <MemoryRouter>
                <PatientSearch/>
            </MemoryRouter>,
        );

        fireEvent.change(screen.getByLabelText('Age Min'), {target: {value: '30'}});
        fireEvent.change(screen.getByLabelText('Age Max'), {target: {value: '40'}});
        fireEvent.click(screen.getByRole('button', {name: 'Search'}));

        expect(usePatients).toHaveBeenLastCalledWith(
            expect.objectContaining({ageMin: 30, ageMax: 40, page: 1}),
        );
    });
});
