import React, { useState, useEffect } from 'react';
import api from '../api/axios';

const AdminDashboard = () => {
    const [stats, setStats] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchStats();
        const interval = setInterval(fetchStats, 5000);
        return () => clearInterval(interval);
    }, []);

    const fetchStats = async () => {
        try {
            const res = await api.get('/admin/dashboard');
            setStats(res.data);
            setLoading(false);
        } catch (err) {
            console.error(err);
        }
    };

    const addBarista = async () => {
        const name = prompt("Enter Barista Name:");
        if (name) {
            try {
                await api.post('/admin/baristas', { name });
                fetchStats();
            } catch (err) {
                alert("Failed to add barista");
            }
        }
    };

    if (loading && !stats) return <div>Loading Dashboard...</div>;

    return (
        <div className="space-y-8">
            <div className="flex justify-between items-center">
                <h1 className="text-3xl font-bold text-coffee-900">Operations Dashboard</h1>
                <button onClick={addBarista} className="btn-primary">Add Barista</button>
            </div>

            {/* Stats Cards */}
            <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div className="card bg-coffee-50 border-coffee-200">
                    <h3 className="text-sm font-bold text-coffee-600 uppercase">Pending Orders</h3>
                    <p className="text-3xl font-bold text-coffee-900">{stats.pendingCount}</p>
                </div>
                <div className="card bg-coffee-50 border-coffee-200">
                    <h3 className="text-sm font-bold text-coffee-600 uppercase">Avg Wait Time</h3>
                    <p className="text-3xl font-bold text-coffee-900">{stats.avgWaitTimeMinutes.toFixed(1)} <span className="text-sm font-normal">min</span></p>
                </div>
                <div className="card bg-coffee-50 border-coffee-200">
                    <h3 className="text-sm font-bold text-coffee-600 uppercase">Active Baristas</h3>
                    <p className="text-3xl font-bold text-coffee-900">{stats.baristas.length}</p>
                </div>
                <div className="card bg-coffee-50 border-coffee-200">
                    <h3 className="text-sm font-bold text-coffee-600 uppercase">System Status</h3>
                    <p className="text-xl font-bold text-green-600">OPERATIONAL</p>
                </div>
            </div>

            <div className="grid lg:grid-cols-2 gap-8">
                {/* Active Queue */}
                <div className="space-y-4">
                    <h2 className="text-xl font-bold flex items-center gap-2">
                        <span>📋 Active Queue</span>
                        <span className="text-sm font-normal text-gray-500">(Sorted by Priority)</span>
                    </h2>
                    <div className="space-y-3">
                        {stats.queue.length === 0 ? (
                            <div className="text-gray-500 italic">No pending orders.</div>
                        ) : (
                            stats.queue.map(order => (
                                <div key={order.id} className={`p-4 rounded-lg border flex justify-between items-center ${order.emergency ? 'bg-red-50 border-red-200' : 'bg-white border-gray-200'
                                    }`}>
                                    <div>
                                        <div className="flex items-center gap-2">
                                            <span className="font-bold">Order #{order.id}</span>
                                            {order.emergency && <span className="bg-red-500 text-white text-xs px-2 py-0.5 rounded animate-pulse">URGENT</span>}
                                            <span className="text-xs bg-gray-100 px-2 py-0.5 rounded text-gray-600">Score: {order.priorityScore}</span>
                                        </div>
                                        <div className="text-sm text-gray-600 mt-1">
                                            {order.items.map(i => `${i.quantity}x ${i.drinkType}`).join(', ')}
                                        </div>
                                        <div className="text-xs text-gray-400 mt-1">
                                            Diff: {new Date(new Date().getTime() - new Date(order.orderTime).getTime()).getMinutes()} min wait
                                        </div>
                                    </div>
                                    <div className="text-right">
                                        <div className={`text-sm font-bold ${order.status === 'ASSIGNED' ? 'text-blue-600' :
                                                order.status === 'PREPARING' ? 'text-orange-600' : 'text-gray-600'
                                            }`}>
                                            {order.status}
                                        </div>
                                        {order.assignedBarista && (
                                            <div className="text-xs text-gray-500">{order.assignedBarista.name}</div>
                                        )}
                                    </div>
                                </div>
                            ))
                        )}
                    </div>
                </div>

                {/* Barista Status */}
                <div className="space-y-4">
                    <h2 className="text-xl font-bold">☕ Barista Status</h2>
                    <div className="grid gap-4">
                        {stats.baristas.map(barista => (
                            <div key={barista.id} className="bg-white p-4 rounded-lg shadow-sm border border-gray-200 flex justify-between items-center">
                                <div className="flex items-center gap-3">
                                    <div className={`w-3 h-3 rounded-full ${barista.status === 'IDLE' ? 'bg-green-500' : 'bg-orange-500'
                                        }`} title={barista.status}></div>
                                    <div>
                                        <h3 className="font-bold">{barista.name}</h3>
                                        <p className="text-xs text-gray-500">Orders Processed: {barista.currentOrdersCount}</p>
                                    </div>
                                </div>
                                <div className="text-right">
                                    <span className={`px-3 py-1 rounded-full text-xs font-bold ${barista.status === 'IDLE' ? 'bg-green-100 text-green-700' : 'bg-orange-100 text-orange-700'
                                        }`}>
                                        {barista.status}
                                    </span>
                                    <p className="text-xs text-gray-400 mt-1">Load: {barista.totalPrepTimeMinutes} min</p>
                                </div>
                            </div>
                        ))}
                    </div>
                </div>
            </div>
        </div>
    );
};

export default AdminDashboard;
