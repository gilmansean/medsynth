// src/services/api.ts
import axios from 'axios';
import type {Patient} from '../types/PatientInterface';

// Get the base URL from the environment variable, with a fallback
const baseURL = import.meta.env.VITE_API_BASE_URL || '/v1';

// Create an Axios client with the base URL for the API
const apiClient = axios.create({
    baseURL,
});

type RawPatientsResponse = {
    patients: Patient[];
    page: number;
    pageSize: number;
    totalCount: number;
};

// Function to fetch all patients (server-side paginated)
export const fetchPatients = async (filters: Record<string, unknown> = {}) => {
    const response = await apiClient.get<RawPatientsResponse>('/patients', {params: filters});
    const data = response.data;

    if (import.meta.env.DEV) {
        console.debug('fetchPatients response:', data);
    }

    return {
        items: data.patients,
        page: data.page,
        pageSize: data.pageSize,
        totalPages: Math.max(1, Math.ceil(data.totalCount / data.pageSize)),
        totalElements: data.totalCount,
    };
};

// Function to fetch a specific patient by ID
export const fetchPatientById = async (patientId: string) => {
    const response = await apiClient.get<Patient>(`/patients/${patientId}`);
    return response.data;
};

// Function to delete a patient by ID
export const deletePatient = async (patientId: string) => {
    const response = await apiClient.delete(`/patients/${patientId}`);
    return response.data;
};

export type StatsSummary = {
    totalCount: number;
    averageAge: number;
    genderDistribution: Record<string, number>;
};

export const fetchStatsSummary = async () => {
    const response = await apiClient.get<StatsSummary>('/stats/summary');

    if (import.meta.env.DEV) {
        console.debug('fetchStatsSummary response:', response.data);
    }

    return response.data;
};
