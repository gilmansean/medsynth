// src/types/patient.ts
export interface Patient {
    id: string;
    firstName?: string;
    lastName?: string;
    gender?: 'male' | 'female' | 'other' | 'unknown';
    age?: number;
}
