import React, { useState, useEffect } from 'react';
import axios from 'axios';
import '../index.css';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const BaristaPanel = () => {
    const [baristas, setBaristas] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const fetchBaristas = async () => {
        try {
            const token = localStorage.getItem('token');
            const response = await axios.get(`${API_URL}/api/admin/baristas`, {
                headers: token ? { Authorization: `Bearer ${token}` } : {}
            });
            setBaristas(response.data);
            setLoading(false);
        } catch (err) {
            console.error('Error fetching baristas:', err);
            setError(err.message);
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchBaristas();
        const interval = setInterval(fetchBaristas, 3000); // Poll every 3 seconds
        return () => clearInterval(interval);
    }, []);

    const calculateAvgLoad = () => {
        if (baristas.length === 0) return 0;
        const totalLoad = baristas.reduce((sum, b) => sum + b.totalPrepTimeMinutes, 0);
        return totalLoad / baristas.length;
    };

    const getLoadRatio = (barista) => {
        const avgLoad = calculateAvgLoad();
        if (avgLoad === 0) return 1.0;
        return barista.totalPrepTimeMinutes / avgLoad;
    };

    const getLoadClassification = (ratio) => {
        if (ratio > 1.2) return { label: 'Overloaded', class: 'danger' };
        if (ratio < 0.8) return { label: 'Underutilized', class: 'info' };
        return { label: 'Normal Load', class: 'success' };
    };

    if (loading) {
        return (
            <div className="container mt-5">
                <div className="d-flex justify-content-center">
                    <div className="spinner-border text-primary" role="status">
                        <span className="visually-hidden">Loading...</span>
                    </div>
                </div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="container mt-5">
                <div className="alert alert-danger" role="alert">
                    Error loading baristas: {error}
                </div>
            </div>
        );
    }

    const avgLoad = calculateAvgLoad();

    return (
        <div className="container mt-4">
            <h2 className="mb-4">Barista Monitoring Panel</h2>

            <div className="row mb-4">
                <div className="col-md-12">
                    <div className="card">
                        <div className="card-header bg-primary text-white">
                            <h5 className="mb-0">Workload Overview</h5>
                        </div>
                        <div className="card-body">
                            <div className="mb-3">
                                <strong>Average Workload:</strong> {avgLoad.toFixed(1)} minutes
                            </div>
                            <div className="progress" style={{ height: '30px' }}>
                                {baristas.map((barista, index) => {
                                    const percentage = calculateAvgLoad() === 0 ? 0 : (barista.totalPrepTimeMinutes / (calculateAvgLoad() * baristas.length)) * 100;
                                    const loadClass = getLoadClassification(getLoadRatio(barista));
                                    return (
                                        <div
                                            key={barista.id}
                                            className={`progress-bar bg-${loadClass.class}`}
                                            role="progressbar"
                                            style={{ width: `${percentage}%` }}
                                            aria-valuenow={percentage}
                                            aria-valuemin="0"
                                            aria-valuemax="100"
                                        >
                                            {barista.name}
                                        </div>
                                    );
                                })}
                            </div>
                            <div className="mt-2">
                                <small className="text-muted">
                                    <span className="badge bg-danger me-2">Red</span> Overloaded ({'>'} 1.2x avg)
                                    <span className="badge bg-success mx-2">Green</span> Normal (0.8x - 1.2x avg)
                                    <span className="badge bg-info mx-2">Blue</span> Underutilized ({'<'} 0.8x avg)
                                </small>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div className="row">
                {baristas.map((barista) => {
                    const loadRatio = getLoadRatio(barista);
                    const loadClass = getLoadClassification(loadRatio);

                    return (
                        <div key={barista.id} className="col-md-4 mb-4">
                            <div className={`card border-${loadClass.class}`}>
                                <div className={`card-header bg-${loadClass.class} text-white`}>
                                    <div className="d-flex justify-content-between align-items-center">
                                        <h5 className="mb-0">{barista.name}</h5>
                                        <span className={`badge ${barista.status === 'IDLE' ? 'bg-light text-dark' : 'bg-warning text-dark'}`}>
                                            {barista.status}
                                        </span>
                                    </div>
                                </div>
                                <div className="card-body">
                                    <div className="mb-3">
                                        <div className="d-flex justify-content-between">
                                            <strong>Current Orders:</strong>
                                            <span className="badge bg-primary">{barista.currentOrdersCount}</span>
                                        </div>
                                    </div>

                                    <div className="mb-3">
                                        <div className="d-flex justify-content-between">
                                            <strong>Total Prep Time:</strong>
                                            <span>{barista.totalPrepTimeMinutes} min</span>
                                        </div>
                                    </div>

                                    <div className="mb-3">
                                        <div className="d-flex justify-content-between">
                                            <strong>Workload Ratio:</strong>
                                            <span className={`badge bg-${loadClass.class}`}>
                                                {loadRatio.toFixed(2)}x
                                            </span>
                                        </div>
                                        <div className="progress mt-2" style={{ height: '20px' }}>
                                            <div
                                                className={`progress-bar bg-${loadClass.class}`}
                                                role="progressbar"
                                                style={{ width: `${Math.min(loadRatio * 50, 100)}%` }}
                                                aria-valuenow={loadRatio * 50}
                                                aria-valuemin="0"
                                                aria-valuemax="100"
                                            >
                                                {loadClass.label}
                                            </div>
                                        </div>
                                    </div>

                                    {barista.status === 'BUSY' && (
                                        <div className="alert alert-info mb-0">
                                            <small>
                                                <i className="bi bi-clock"></i> Working on {barista.currentOrdersCount} order(s)
                                            </small>
                                        </div>
                                    )}

                                    {barista.status === 'IDLE' && (
                                        <div className="alert alert-success mb-0">
                                            <small>
                                                <i className="bi bi-check-circle"></i> Ready for new orders
                                            </small>
                                        </div>
                                    )}
                                </div>
                            </div>
                        </div>
                    );
                })}
            </div>
        </div>
    );
};

export default BaristaPanel;
