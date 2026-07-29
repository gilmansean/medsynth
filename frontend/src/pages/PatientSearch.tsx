// src/pages/PatientSearch.tsx
import React, {useState} from 'react';
import {Link} from 'react-router-dom';
import {usePatients} from '../hooks/usePatientsHook';
import type {Patient} from '../types/PatientInterface';
import Pagination from '../components/PaginationComponent';

const PatientSearch: React.FC = () => {
    // Local form state
    const [name, setName] = useState<string>('');
    const [gender, setGender] = useState<string>('');
    const [ageMin, setAgeMin] = useState<number | ''>('');
    const [ageMax, setAgeMax] = useState<number | ''>('');

    // Server-side pagination state
    const [page, setPage] = useState<number>(1);       // 1-based
    const [pageSize, setPageSize] = useState<number>(10);

    // "Applied" filters trigger the query; form edits won't refetch until Search
    const [appliedFilters, setAppliedFilters] = useState({
        name: '',
        gender: '',
        ageMin: '' as number | '',
        ageMax: '' as number | '',
        page: 1,
        pageSize: 10,
    });

    const {data, isLoading, isError, error, isFetching} = usePatients(appliedFilters);

    const onSearch = (e: React.FormEvent) => {
        e.preventDefault();
        const next = {name, gender, ageMin, ageMax, page: 1, pageSize};
        setAppliedFilters(next);
        setPage(1);
    };

    const onChangePage = (nextPage: number) => {
        setPage(nextPage);
        const next = {...appliedFilters, page: nextPage, pageSize};
        setAppliedFilters(next);
    };

    const onChangePageSize = (size: number) => {
        setPageSize(size);
        const next = {...appliedFilters, page: 1, pageSize: size};
        setAppliedFilters(next);
        setPage(1);
    };

    const rows: Patient[] = Array.isArray(data?.items) ? data!.items : [];
    const totalPages = data?.totalPages ?? 1;
    const totalElements = data?.totalElements;

    return (
        <>
            <h1 className="mb-3">Patient Search</h1>
            <p className="text-muted">Use filters to refine results. Data is fetched from the API.</p>

            <div className="card p-3 mb-3">
                <form className="row g-3" onSubmit={onSearch}>
                    <div className="col-md-4">
                        <label className="form-label" htmlFor="patient-name">Name</label>
                        <input
                            id="patient-name"
                            className="form-control"
                            placeholder="e.g., Jane Doe"
                            value={name}
                            onChange={(e) => setName(e.target.value)}
                        />
                    </div>
                    <div className="col-md-3">
                        <label className="form-label" htmlFor="patient-gender">Gender</label>
                        <select
                            id="patient-gender"
                            className="form-select"
                            value={gender}
                            onChange={(e) => setGender(e.target.value)}
                        >
                            <option value="">Any</option>
                            <option value="female">Female</option>
                            <option value="male">Male</option>
                            <option value="other">Other</option>
                            <option value="unknown">Unknown</option>
                        </select>
                    </div>
                    <div className="col-md-2">
                        <label className="form-label" htmlFor="patient-age-min">Age Min</label>
                        <input
                            id="patient-age-min"
                            type="number"
                            className="form-control"
                            min={0}
                            value={ageMin}
                            onChange={(e) => setAgeMin(e.target.value === '' ? '' : Number(e.target.value))}
                        />
                    </div>
                    <div className="col-md-2">
                        <label className="form-label" htmlFor="patient-age-max">Age Max</label>
                        <input
                            id="patient-age-max"
                            type="number"
                            className="form-control"
                            min={0}
                            value={ageMax}
                            onChange={(e) => setAgeMax(e.target.value === '' ? '' : Number(e.target.value))}
                        />
                    </div>
                    <div className="col-md-1 d-flex align-items-end">
                        <button type="submit" className="btn btn-primary w-100">
                            {isFetching ? 'Searching…' : 'Search'}
                        </button>
                    </div>
                </form>
            </div>

            <div className="d-flex justify-content-between align-items-center mb-2">
                <small className="text-muted">
                    {typeof totalElements === 'number'
                        ? `${totalElements} total`
                        : rows.length > 0
                            ? `${rows.length} result${rows.length !== 1 ? 's' : ''}`
                            : 'No results'}
                </small>
                <div className="d-flex align-items-center gap-2">
                    <label className="form-label mb-0" htmlFor="patient-page-size">Page size</label>
                    <select
                        id="patient-page-size"
                        className="form-select"
                        style={{width: 90}}
                        value={pageSize}
                        onChange={(e) => onChangePageSize(Number(e.target.value))}
                    >
                        <option value={5}>5</option>
                        <option value={10}>10</option>
                        <option value={25}>25</option>
                    </select>
                </div>
            </div>

            <div className="card">
                <div className="table-responsive">
                    <table className="table table-hover align-middle mb-0">
                        <thead className="table-light">
                        <tr>
                            <th>Patient ID</th>
                            <th>Name</th>
                            <th>Gender</th>
                            <th>Age</th>
                            <th/>
                        </tr>
                        </thead>
                        <tbody>
                        {isLoading ? (
                            <tr>
                                <td colSpan={5}>
                                    <div className="py-4 text-center text-muted">Loading…</div>
                                </td>
                            </tr>
                        ) : isError ? (
                            <tr>
                                <td colSpan={5}>
                                    <div className="py-4 text-center text-danger">
                                        Failed to load patients{error?.message ? `: ${error.message}` : ''}
                                    </div>
                                </td>
                            </tr>
                        ) : (data && rows.length === 0) ? (
                            <tr>
                                <td colSpan={5}>
                                    <div className="py-4 text-center text-muted">No patients found</div>
                                </td>
                            </tr>
                        ) : (
                            rows.map((patient: Patient) => (
                                <tr key={patient.id}>
                                    <td>{patient.id}</td>
                                    <td>{[patient.firstName, patient.lastName].filter(Boolean).join(' ') || '—'}</td>
                                    <td className="text-capitalize">{patient.gender ?? '—'}</td>
                                    <td>{patient.age ?? '—'}</td>
                                    <td className="text-end">
                                        <Link to={`/patient/${patient.id}`}
                                              className="btn btn-outline-secondary btn-sm">
                                            View
                                        </Link>
                                    </td>
                                </tr>
                            ))
                        )}
                        </tbody>
                    </table>
                </div>

                <Pagination page={page} totalPages={totalPages ?? 1} onPageChange={onChangePage}/>
            </div>
        </>
    );
};

export default PatientSearch;
