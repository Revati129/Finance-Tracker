import React from 'react';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
  Filler,
} from 'chart.js';
import { Line, Bar, Doughnut } from 'react-chartjs-2';

// Register Chart.js components
ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
  Filler
);

/**
 * Reusable chart component wrapping Chart.js.
 * Supports Line, Bar, and Doughnut chart types.
 */

// Chart color palette
const CHART_COLORS = [
  '#667eea', '#764ba2', '#f5576c', '#4facfe',
  '#38ef7d', '#f7b733', '#a855f7', '#ec4899',
  '#06b6d4', '#84cc16', '#f97316', '#6366f1',
];

const CHART_COLORS_ALPHA = CHART_COLORS.map(c => c + '20');

function ChartComponent({ type = 'line', data, title, height = 300 }) {
  if (!data || (!data.labels?.length && !data.datasets?.length)) {
    return (
      <div className="empty-state" style={{ padding: 40 }}>
        <div className="empty-state-icon">📊</div>
        <p>No data available for chart</p>
      </div>
    );
  }

  const commonOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        display: type === 'doughnut',
        position: 'bottom',
        labels: {
          usePointStyle: true,
          padding: 20,
          font: {
            family: "'Inter', sans-serif",
            size: 12,
          },
        },
      },
      title: {
        display: !!title,
        text: title,
        font: {
          family: "'Inter', sans-serif",
          size: 14,
          weight: '700',
        },
        padding: { bottom: 16 },
      },
      tooltip: {
        backgroundColor: 'rgba(0, 0, 0, 0.8)',
        titleFont: { family: "'Inter', sans-serif", weight: '600' },
        bodyFont: { family: "'Inter', sans-serif" },
        padding: 12,
        cornerRadius: 8,
        callbacks: {
          label: function(context) {
            let label = context.dataset.label || '';
            if (label) label += ': ';
            label += '$' + (context.parsed.y ?? context.parsed ?? 0).toFixed(2);
            return label;
          },
        },
      },
    },
  };

  const lineBarOptions = {
    ...commonOptions,
    scales: {
      x: {
        grid: { display: false },
        ticks: {
          font: { family: "'Inter', sans-serif", size: 11 },
        },
      },
      y: {
        beginAtZero: true,
        grid: {
          color: 'rgba(0, 0, 0, 0.05)',
          drawBorder: false,
        },
        ticks: {
          font: { family: "'Inter', sans-serif", size: 11 },
          callback: (value) => '$' + value,
        },
      },
    },
  };

  const doughnutOptions = {
    ...commonOptions,
    cutout: '70%',
    plugins: {
      ...commonOptions.plugins,
      tooltip: {
        ...commonOptions.plugins.tooltip,
        callbacks: {
          label: function(context) {
            const label = context.label || '';
            const value = context.parsed;
            const total = context.chart.data.datasets[0].data.reduce((a, b) => a + b, 0);
            const percentage = ((value / total) * 100).toFixed(1);
            return `${label}: $${value.toFixed(2)} (${percentage}%)`;
          },
        },
      },
    },
  };

  // Style datasets with our color palette
  const styledData = {
    ...data,
    datasets: data.datasets?.map((dataset, index) => {
      const baseColor = CHART_COLORS[index % CHART_COLORS.length];

      if (type === 'doughnut') {
        return {
          ...dataset,
          backgroundColor: dataset.backgroundColor || CHART_COLORS.slice(0, dataset.data?.length),
          borderWidth: 0,
          hoverOffset: 8,
        };
      }

      if (type === 'line') {
        return {
          ...dataset,
          borderColor: dataset.borderColor || baseColor,
          backgroundColor: dataset.backgroundColor || CHART_COLORS_ALPHA[index % CHART_COLORS_ALPHA.length],
          borderWidth: 3,
          pointRadius: 4,
          pointHoverRadius: 7,
          pointBackgroundColor: baseColor,
          tension: 0.4,
          fill: true,
        };
      }

      // Bar chart
      return {
        ...dataset,
        backgroundColor: dataset.backgroundColor || CHART_COLORS.slice(0, dataset.data?.length),
        borderRadius: 8,
        borderSkipped: false,
        maxBarThickness: 50,
      };
    }),
  };

  const renderChart = () => {
    switch (type) {
      case 'bar':
        return <Bar data={styledData} options={lineBarOptions} />;
      case 'doughnut':
        return <Doughnut data={styledData} options={doughnutOptions} />;
      case 'line':
      default:
        return <Line data={styledData} options={lineBarOptions} />;
    }
  };

  return (
    <div className="chart-container" style={{ height }}>
      {renderChart()}
    </div>
  );
}

export default ChartComponent;
