// frontend/src/hooks/useStatsSummary.ts
import {useQuery} from '@tanstack/react-query';
import {fetchStatsSummary, type StatsSummary} from '../services/api';

export function useStatsSummary() {
    return useQuery<StatsSummary, Error>({
        queryKey: ['stats', 'summary'],
        queryFn: fetchStatsSummary,
        staleTime: 30_000,
    });
}
