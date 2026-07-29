// src/components/Pagination.tsx
import React from 'react';

type Props = {
    page: number; // 1-based
    totalPages: number;
    onPageChange: (page: number) => void;
};

const Pagination: React.FC<Props> = ({page, totalPages, onPageChange}) => {
    if (!totalPages || totalPages <= 1) return null;

    const canPrev = page > 1;
    const canNext = page < totalPages;

    return (
        <nav className="d-flex justify-content-between align-items-center p-3">
            <button
                type="button"
                className="btn btn-outline-secondary"
                disabled={!canPrev}
                onClick={() => canPrev && onPageChange(page - 1)}
            >
                ‹ Prev
            </button>
            <span className="text-muted">
        Page {page} of {totalPages}
      </span>
            <button
                type="button"
                className="btn btn-outline-secondary"
                disabled={!canNext}
                onClick={() => canNext && onPageChange(page + 1)}
            >
                Next ›
            </button>
        </nav>
    );
};

export default Pagination;
