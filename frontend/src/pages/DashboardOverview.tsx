import React from 'react';
import {useStatsSummary} from '../hooks/useStatsSummaryHook';
import GenderDonutChart from '../components/GenderDonutChart';

const DashboardOverview: React.FC = () => {
    const {data, isLoading, isError, error, refetch} = useStatsSummary();

    return (
        <>
            <div className="d-flex align-items-center justify-content-between mb-3">
                <h1 className="mb-0">Dashboard</h1>
                <button className="btn btn-outline-secondary btn-sm" onClick={() => refetch()}>
                    Refresh
                </button>
            </div>

            {isLoading ? (
                <div className="card p-4 text-muted">Loading…</div>
            ) : isError ? (
                <div className="card p-4 text-danger">
                    Failed to load summary{error?.message ? `: ${error.message}` : ''}
                </div>
            ) : (
                <>
                    <div className="row g-3 mb-3">
                        <div className="col-md-4">
                            <div className="card p-3">
                                <h5>Total Patients</h5>
                                <div className="display-6">
                                    {typeof data?.totalCount === 'number' ? data.totalCount : '—'}
                                </div>
                            </div>
                        </div>
                        <div className="col-md-8">
                            <div className="card p-3">
                                <GenderDonutChart
                                    female={data?.genderDistribution?.female}
                                    male={data?.genderDistribution?.male}
                                    other={data?.genderDistribution?.other}
                                    unknown={data?.genderDistribution?.unknown}
                                />
                            </div>
                        </div>
                    </div>

                    {/* Placeholders for future charts/cards */}
                    <div className="row g-3">
                        <div className="col-md-6">
                            <div className="card p-3">
                                <h5>Age Distribution</h5>
                                <div className="text-muted">Chart to be added</div>
                            </div>
                        </div>
                        <div className="col-md-6">
                            <div className="card p-3">
                                <h5>Conditions Overview</h5>
                                <div className="text-muted">Chart to be added</div>
                            </div>
                        </div>
                    </div>
                </>
            )}
        </>
    );
};

export default DashboardOverview;
