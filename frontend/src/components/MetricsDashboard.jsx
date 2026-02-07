import React, { useState, useEffect } from 'react';
import axios from 'axios';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const MetricsDashboard = () => {
    const [metrics, setMetrics] = useState(null);
    const [simulationResult, setSimulationResult] = useState(null);
    const [baristaPerformance, setBaristaPerformance] = useState([]);
    const [loading, setLoading] = useState(true);
    const [simulationLoading, setSimulationLoading] = useState(false);
    const [error, setError] = useState(null);
    const [testCaseCount, setTestCaseCount] = useState(10);

    const fetchMetrics = async () => {
        try {
            const token = localStorage.getItem('token');
            const response = await axios.get(`${API_URL}/api/admin/metrics`, {
                headers: token ? { Authorization: `Bearer ${token}` } : {}
            });
            setMetrics(response.data);
            setLoading(false);
        } catch (err) {
            setError(err.message);
            setLoading(false);
        }
    };

    const fetchBaristaPerformance = async () => {
        try {
            const token = localStorage.getItem('token');
            const response = await axios.get(`${API_URL}/api/admin/metrics/baristas`, {
                headers: token ? { Authorization: `Bearer ${token}` } : {}
            });
            setBaristaPerformance(response.data);
        } catch (err) {
            console.error(err);
        }
    };

    const runSimulation = async () => {
        setSimulationLoading(true);
        setError(null);

        try {
            const token = localStorage.getItem('token');
            const response = await axios.post(
                `${API_URL}/api/admin/simulation/run?testCases=${testCaseCount}`,
                {},
                { headers: token ? { Authorization: `Bearer ${token}` } : {} }
            );

            setSimulationResult(response.data);
        } catch (err) {
            setError(err.response?.data?.message || err.message);
        }

        setSimulationLoading(false);
    };

    useEffect(() => {
        fetchMetrics();
        fetchBaristaPerformance();
        const interval = setInterval(() => {
            fetchMetrics();
            fetchBaristaPerformance();
        }, 10000);
        return () => clearInterval(interval);
    }, []);

    if (loading) {
        return (
            <div className="flex justify-center items-center h-screen">
                <div className="w-10 h-10 border-4 border-gray-300 border-t-black rounded-full animate-spin"></div>
            </div>
        );
    }

    return (
        <div className="p-6 bg-gray-100 min-h-screen">
            <div className="max-w-7xl mx-auto space-y-6">

                <div>
                    <h1 className="text-2xl font-bold">☕ Performance Metrics Dashboard</h1>
                    <p className="text-gray-600">Monitoring and simulation analytics</p>
                </div>

                {error && (
                    <div className="bg-red-100 text-red-700 p-3 rounded flex justify-between">
                        <span>{error}</span>
                        <button onClick={() => setError(null)}>✕</button>
                    </div>
                )}

                <div className="bg-white p-4 rounded shadow space-y-3">
                    <h2 className="font-semibold">Simulation Controls</h2>

                    <div className="flex flex-wrap gap-4 items-end">
                        <div>
                            <label className="block font-medium mb-1">
                                Number of Test Cases
                            </label>

                            <select
                                value={testCaseCount}
                                onChange={(e) => setTestCaseCount(parseInt(e.target.value))}
                                className="border p-2 rounded w-40"
                                disabled={simulationLoading}
                            >
                                {[...Array(10)].map((_, i) => (
                                    <option key={i + 1}>{i + 1}</option>
                                ))}
                            </select>

                            <p className="text-sm text-gray-500 mt-1">
                                Each test case generates 50 orders between 7–10 AM
                            </p>
                        </div>

                        <button
                            onClick={runSimulation}
                            disabled={simulationLoading}
                            className="bg-green-600 text-white px-4 py-2 rounded"
                        >
                            {simulationLoading ? "Running..." : "Run Simulation"}
                        </button>

                        {simulationResult && (
                            <div className="bg-green-100 text-green-700 p-2 rounded">
                                Simulation Complete! {simulationResult.totalSimulatedOrders} orders generated.
                            </div>
                        )}
                    </div>
                </div>

                {simulationResult && (
                    <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                        <SummaryCard title="Total Orders" value={simulationResult.totalSimulatedOrders} />
                        <SummaryCard title="Satisfaction Rate" value={`${simulationResult.overallSatisfactionRate.toFixed(1)}%`} />
                        <SummaryCard title="Avg Wait" value={`${simulationResult.overallAvgWaitTime.toFixed(1)} min`} />
                        <SummaryCard title="Top Barista" value={simulationResult.mostEfficientBarista} />
                    </div>
                )}

                {simulationResult && (
                    <SimpleTable
                        title="Test Case Results"
                        data={simulationResult.testCases}
                    />
                )}

                {metrics && (
                    <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                        <SummaryCard title="Total Orders" value={metrics.totalOrders} />
                        <SummaryCard title="Completed" value={metrics.completedOrders} />
                        <SummaryCard title="Avg Wait" value={`${metrics.avgWaitTimeMinutes.toFixed(1)} min`} />
                        <SummaryCard title="Timeout Rate" value={`${metrics.timeoutRate.toFixed(1)}%`} />
                    </div>
                )}

            </div>
        </div>
    );
};

/* ---------- Helper Components ---------- */

const SummaryCard = ({ title, value }) => (
    <div className="bg-white p-4 rounded shadow">
        <div className="text-gray-500 text-sm">{title}</div>
        <div className="text-xl font-bold">{value}</div>
    </div>
);

const SimpleTable = ({ title, data }) => (
    <div className="bg-white p-4 rounded shadow overflow-x-auto">
        <h2 className="font-semibold mb-3">{title}</h2>

        <table className="w-full border">
            <thead className="bg-gray-100">
                <tr>
                    <th className="p-2 border">Case</th>
                    <th className="p-2 border">Orders</th>
                    <th className="p-2 border">Avg Wait</th>
                    <th className="p-2 border">Satisfied</th>
                    <th className="p-2 border">Complaints</th>
                </tr>
            </thead>
            <tbody>
                {data.map(tc => (
                    <tr key={tc.testCaseNumber}>
                        <td className="border p-2">#{tc.testCaseNumber}</td>
                        <td className="border p-2">{tc.totalOrders}</td>
                        <td className="border p-2">{tc.avgWaitingTime.toFixed(1)}</td>
                        <td className="border p-2">{tc.satisfiedCustomers}</td>
                        <td className="border p-2">{tc.complainingCustomers}</td>
                    </tr>
                ))}
            </tbody>
        </table>
    </div>
);

export default MetricsDashboard;