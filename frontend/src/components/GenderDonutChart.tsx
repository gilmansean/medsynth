// frontend/src/components/GenderDonutChart.tsx
import React, {useEffect, useRef} from 'react';
import {ArcElement, Chart, type ChartData, type ChartOptions, Legend, Tooltip,} from 'chart.js';

Chart.register(ArcElement, Tooltip, Legend);

type Props = {
    male?: number;
    female?: number;
    other?: number;
    unknown?: number;
    title?: string;
};

const GenderDonutChart: React.FC<Props> = ({
                                               male = 0,
                                               female = 0,
                                               other = 0,
                                               unknown = 0,
                                               title = 'Gender Breakdown',
                                           }) => {
    const canvasRef = useRef<HTMLCanvasElement | null>(null);
    const chartRef = useRef<Chart | null>(null);

    useEffect(() => {
        if (!canvasRef.current) return;

        const data: ChartData<'doughnut'> = {
            labels: ['Female', 'Male', 'Other', 'Unknown'],
            datasets: [
                {
                    label: 'Patients',
                    data: [female, male, other, unknown],
                    backgroundColor: ['#7da0fa', '#60d394', '#f6bd60', '#c4c4c4'],
                    borderWidth: 1,
                },
            ],
        };

        const options: ChartOptions<'doughnut'> = {
            responsive: true,
            plugins: {
                legend: {position: 'bottom'},
                title: {display: true, text: title},
            },
            cutout: '60%',
        };

        if (chartRef.current) chartRef.current.destroy();

        chartRef.current = new Chart(canvasRef.current, {
            type: 'doughnut',
            data,
            options,
        });

        return () => {
            chartRef.current?.destroy();
            chartRef.current = null;
        };
    }, [male, female, other, unknown, title]);

    return <canvas ref={canvasRef}/>;
};

export default GenderDonutChart;
