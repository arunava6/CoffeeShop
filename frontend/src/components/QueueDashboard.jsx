import React, { useState, useEffect } from 'react';
import axios from 'axios';
import '../index.css';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const QueueDashboard = () => {
    const [queueData, setQueueData] = useState({ queue: [], queueLength: 0 });
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const fetchQueueStatus = async () => {
        try {
            const token = localStorage.getItem('token');
            const response = await axios.get(`${API_URL}/api/orders/queue`, {
                headers: token ? { Authorization: `Bearer ${token}` } : {}
            });
            setQueueData(response.data);
            setLoading(false);
        } catch (err) {
            console.error('Error fetching queue:', err);
            setError(err.message);
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchQueueStatus();
        const interval = setInterval(fetchQueueStatus, 3000); // Poll every 3 seconds
        return () => clearInterval(interval);
    }, []);

    const getWaitTimeColor = (waitTimeMinutes) => {
        if (waitTimeMinutes < 5) return 'text-success';
        if (waitTimeMinutes < 8) return 'text-warning';
        return 'text-danger';
    };

    const getWaitTimeBadge = (waitTimeMinutes) => {
        if (waitTimeMinutes < 5) return 'badge bg-success';
        if (waitTimeMinutes < 8) return 'badge bg-warning';
        return 'badge bg-danger';
    };

    const calculateWaitTime = (orderTime) => {
        const now = new Date();
        const ordered = new Date(orderTime);
        return Math.floor((now - ordered) / 60000); // Convert to minutes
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
                    Error loading queue: {error}
                </div>
            </div>
        );
    }

    return (
        <div className="container mt-4">
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2>Order Queue Dashboard</h2>
                <div className="badge bg-primary fs-5">
                    {queueData.queueLength} orders in queue
                </div>
            </div>

            {queueData.queueLength === 0 ? (
                <div className="alert alert-info" role="alert">
                    <h4 className="alert-heading">Queue is Empty!</h4>
                    <p>No pending orders at the moment.</p>
                </div>
            ) : (
                <div className="table-responsive">
                    <table className="table table-hover table-bordered">
                        <thead className="table-dark">
                            <tr>
                                <th>Position</th>
                                <th>Order ID</th>
                                <th>Customer</th>
                                <th>Drinks</th>
                                <th>Prep Time</th>
                                <th>Priority Score</th>
                                <th>Wait Time</th>
                                <th>Status</th>
                                <th>Emergency</th>
                            </tr>
                        </thead>
                        <tbody>
                            {queueData.queue.map((order, index) => {
                                const waitTime = calculateWaitTime(order.orderTime);
                                return (
                                    <tr key={order.id} className={order.emergency ? 'table-danger' : ''}>
                                        <td className="fw-bold">{index + 1}</td>
                                        <td>#{order.id}</td>
                                        <td>{order.customer?.username || 'Unknown'}</td>
                                        <td>
                                            {order.items?.map(item => (
                                                <span key={item.id} className="badge bg-secondary me-1">
                                                    {item.quantity}x {item.drinkType?.name || 'Unknown'}
                                                </span>
                                            ))}
                                        </td>
                                        <td>{order.totalPrepTime} min</td>
                                        <td>
                                            <span className="badge bg-info">{order.priorityScore}</span>
                                        </td>
                                        <td>
                                            <span className={getWaitTimeBadge(waitTime)}>
                                                {waitTime} min
                                            </span>
                                        </td>
                                        <td>
                                            <span className={`badge ${order.status === 'PENDING' ? 'bg-warning' :
                                                    order.status === 'ASSIGNED' ? 'bg-info' :
                                                        order.status === 'PREPARING' ? 'bg-primary' : 'bg-success'
                                                }`}>
                                                {order.status}
                                            </span>
                                        </td>
                                        <td>
                                            {order.emergency && (
                                                <span className="badge bg-danger">
                                                    <i className="bi bi-exclamation-triangle-fill"></i> EMERGENCY
                                                </span>
                                            )}
                                        </td>
                                    </tr>
                                );
                            })}
                        </tbody>
                    </table>
                </div>
            )}

            <div className="mt-4">
                <div className="card">
                    <div className="card-header bg-light">
                        <h5 className="mb-0">Queue Legend</h5>
                    </div>
                    <div className="card-body">
                        <div className="row">
                            <div className="col-md-4">
                                <span className="badge bg-success me-2">Green</span> Wait time {'<'} 5 minutes
                            </div>
                            <div className="col-md-4">
                                <span className="badge bg-warning me-2">Yellow</span> Wait time 5-8 minutes
                            </div>
                            <div className="col-md-4">
                                <span className="badge bg-danger me-2">Red</span> Wait time {'>'} 8 minutes (Emergency)
                            </div>
                        </div>
                        <div className="row mt-2">
                            <div className="col-12">
                                <small className="text-muted">
                                    <strong>Note:</strong> Orders with higher priority scores are processed first.
                                    Emergency orders are automatically prioritized when wait time exceeds 8 minutes.
                                </small>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default QueueDashboard;
