// src/hooks/usePatientByIdHook.ts
import {useQuery} from '@tanstack/react-query';
import {fetchPatientById} from '../services/api';
import type {Patient} from '../types/PatientInterface';

export function usePatientById(id?: string) {
    return useQuery<Patient, Error>({
        queryKey: ['patient', id],
        queryFn: () => {
            if (!id) throw new Error('Missing patient id');
            return fetchPatientById(id);
        },
        enabled: !!id, // only run when we have an id
        staleTime: 30_000,
    });
}
