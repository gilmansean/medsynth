// src/pages/PatientDetailPage.tsx
import React from 'react';
import {useParams} from 'react-router-dom';
import {usePatientById} from '../hooks/usePatientById';

const PatientDetailPage: React.FC = () => {
    const {id} = useParams<{ id: string }>();
    const {data, isLoading, isError, error} = usePatientById(id);

    if (isLoading) {
        return (
            <>
                <h1 className="mb-3">Patient Detail</h1>
                <div className="card p-3">
                    <div className="text-muted">Loading…</div>
                </div>
            </>
        );
    }

    if (isError) {
        return (
            <>
                <h1 className="mb-3">Patient Detail</h1>
                <div className="card p-3">
                    <div className="text-danger">Failed to load
                        patient{error?.message ? `: ${error.message}` : ''}</div>
                </div>
            </>
        );
    }

    if (!data) {
        return (
            <>
                <h1 className="mb-3">Patient Detail</h1>
                <div className="card p-3">
                    <div className="text-muted">No data</div>
                </div>
            </>
        );
    }

    return (
        <>
            <h1 className="mb-3">Patient Detail</h1>

            <div className="row g-3">
                <div className="col-lg-4">
                    <div className="card p-3">
                        <h5>Demographics</h5>
                        <dl className="row mb-0">
                            <dt className="col-5">ID</dt>
                            <dd className="col-7">{data.id}</dd>

                            <dt className="col-5">Name</dt>
                            <dd className="col-7">
                                {[data.firstName, data.lastName].filter(Boolean).join(' ') || '—'}
                            </dd>

                            <dt className="col-5">Gender</dt>
                            <dd className="col-7 text-capitalize">{data.gender ?? '—'}</dd>

                            <dt className="col-5">Age</dt>
                            <dd className="col-7">{data.age ?? '—'}</dd>
                        </dl>
                    </div>
                </div>

                <div className="col-lg-8">
                    <div className="card p-3">
                        <h5>Timeline</h5>
                        <div className="text-muted">Charts coming soon</div>
                    </div>
                </div>
            </div>
        </>
    );
};

export default PatientDetailPage;
