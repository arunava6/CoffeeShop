import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const Register = () => {
    const [formData, setFormData] = useState({ username: '', password: '', role: 'CUSTOMER' });
    const [error, setError] = useState('');
    const { register } = useAuth();
    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        const result = await register(formData.username, formData.password, formData.role);
        if (result.success) {
            const role = localStorage.getItem('role');
            if (role === 'CUSTOMER') navigate('/customer');
            else navigate('/admin');
        } else {
            setError(result.message);
        }
    };

    return (
        <div className="max-w-md mx-auto mt-12 mb-20 p-8 card">
            <h2 className="text-2xl font-bold mb-6 text-coffee-800 text-center">Create Account</h2>
            {error && <div className="bg-red-100 text-red-700 p-3 rounded mb-4">{error}</div>}

            <form onSubmit={handleSubmit} className="space-y-4">
                <div>
                    <label className="block text-sm font-medium text-coffee-700 mb-1">Username</label>
                    <input
                        type="text"
                        className="input-field"
                        value={formData.username}
                        onChange={(e) => setFormData({ ...formData, username: e.target.value })}
                        required
                    />
                </div>
                <div>
                    <label className="block text-sm font-medium text-coffee-700 mb-1">Password</label>
                    <input
                        type="password"
                        className="input-field"
                        value={formData.password}
                        onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                        required
                    />
                </div>
                <div>
                    <label className="block text-sm font-medium text-coffee-700 mb-1">Role</label>
                    <select
                        className="input-field"
                        value={formData.role}
                        onChange={(e) => setFormData({ ...formData, role: e.target.value })}
                    >
                        <option value="CUSTOMER">Customer</option>
                        <option value="BARISTA">Barista (Staff)</option>
                        <option value="ADMIN">Manager (Admin)</option>
                    </select>
                </div>
                <button type="submit" className="w-full btn-primary mt-4">Sign Up</button>
            </form>
        </div>
    );
};

export default Register;
