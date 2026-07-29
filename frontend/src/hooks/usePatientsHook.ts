// src/hooks/usePatients.ts
import {keepPreviousData, useQuery} from '@tanstack/react-query';
import {fetchPatients} from '../services/api';
import type {Patient} from '../types/PatientInterface';

export interface PatientFilters {
    name?: string;
    gender?: string;
    ageMin?: number | '';
    ageMax?: number | '';
    page?: number;
    pageSize?: number;
}

export interface PatientsPage {
    items: Patient[];
    page?: number;
    pageSize?: number;
    totalPages?: number;
    totalElements?: number;
}

export function usePatients(filters: PatientFilters) {
    const params: Record<string, unknown> = {};
    if (filters.name) params.name = filters.name;
    if (filters.gender) params.gender = filters.gender;
    if (filters.ageMin !== '' && filters.ageMin != null) params.ageMin = Number(filters.ageMin);
    if (filters.ageMax !== '' && filters.ageMax != null) params.ageMax = Number(filters.ageMax);

    // Server-side pagination params; adjust param names if your API expects different ones
    if (filters.page != null) params.page = filters.page;            // assuming 1-based
    if (filters.pageSize != null) params.pageSize = filters.pageSize;

    return useQuery<PatientsPage, Error>({
        queryKey: ['patients', params],
        queryFn: async () => {
            const result = await fetchPatients(params);
            // Ensure shape
            return {
                items: Array.isArray(result.items) ? result.items as Patient[] : [],
                page: result.page,
                pageSize: result.pageSize,
                totalPages: result.totalPages,
                totalElements: result.totalElements,
            };
        },
        staleTime: 30_000,
        placeholderData: keepPreviousData,
    });
}
