import axios from 'axios';
import {beforeEach, describe, expect, it, vi} from 'vitest';
import {deletePatient, fetchPatientById, fetchPatients, fetchStatsSummary,} from './api';

const {get, deleteRequest, create} = vi.hoisted(() => ({
    get: vi.fn(),
    deleteRequest: vi.fn(),
    create: vi.fn(),
}));

vi.mock('axios', () => ({
    default: {
        create: create.mockImplementation(() => ({
            get,
            delete: deleteRequest,
        })),
    },
}));

describe('API service', () => {
    beforeEach(() => {
        get.mockReset();
        deleteRequest.mockReset();
    });

    it('configures the versioned API base path', () => {
        expect(axios.create).toHaveBeenCalledWith({baseURL: '/v1'});
    });

    it('maps the backend patient page contract', async () => {
        get.mockResolvedValue({
            data: {
                patients: [{id: 'p1', firstName: 'Ada', lastName: 'Lovelace'}],
                totalCount: 11,
                page: 2,
                pageSize: 5,
            },
        });

        await expect(fetchPatients({page: 2, pageSize: 5})).resolves.toEqual({
            items: [{id: 'p1', firstName: 'Ada', lastName: 'Lovelace'}],
            totalElements: 11,
            totalPages: 3,
            page: 2,
            pageSize: 5,
        });
        expect(get).toHaveBeenCalledWith('/patients', {
            params: {page: 2, pageSize: 5},
        });
    });

    it('fetches patient details and summary statistics', async () => {
        const patient = {id: 'p1', firstName: 'Ada', lastName: 'Lovelace'};
        const summary = {
            totalCount: 1,
            averageAge: 36,
            genderDistribution: {female: 1},
        };
        get.mockResolvedValueOnce({data: patient}).mockResolvedValueOnce({data: summary});

        await expect(fetchPatientById('p1')).resolves.toEqual(patient);
        await expect(fetchStatsSummary()).resolves.toEqual(summary);
    });

    it('deletes a patient by id', async () => {
        deleteRequest.mockResolvedValue({data: undefined});

        await expect(deletePatient('p1')).resolves.toBeUndefined();
        expect(deleteRequest).toHaveBeenCalledWith('/patients/p1');
    });
});
