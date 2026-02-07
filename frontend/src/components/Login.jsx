import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const Login = () => {
    const [isStaffLogin, setIsStaffLogin] = useState(false);
    const [formData, setFormData] = useState({ username: '', password: '' });
    const [error, setError] = useState('');
    const { login, guestLogin } = useAuth();
    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');

        let result;
        if (isStaffLogin) {
            result = await login(formData.username, formData.password);
        } else {
            result = await guestLogin(formData.username);
        }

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
            <h2 className="text-2xl font-bold mb-6 text-coffee-800 text-center">
                {isStaffLogin ? 'Staff Login' : 'Welcome to Bean & Brew'}
            </h2>

            {error && <div className="bg-red-100 text-red-700 p-3 rounded mb-4">{error}</div>}

            <form onSubmit={handleSubmit} className="space-y-4">
                <div>
                    <label className="block text-sm font-medium text-coffee-700 mb-1">
                        {isStaffLogin ? 'Username' : 'Username (Login / Signup)'}
                    </label>
                    <input
                        type="text"
                        className="input-field"
                        placeholder={isStaffLogin ? "Enter username" : "Enter a unique username"}
                        value={formData.username}
                        onChange={(e) => setFormData({ ...formData, username: e.target.value })}
                        required
                    />
                </div>

                {isStaffLogin && (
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
                )}

                <button type="submit" className="w-full btn-primary mt-4">
                    {isStaffLogin ? 'Login' : 'Start Ordering'}
                </button>
            </form>

            <div className="mt-6 text-center border-t border-gray-100 pt-4">
                <button
                    onClick={() => {
                        setIsStaffLogin(!isStaffLogin);
                        setError('');
                        setFormData({ username: '', password: '' });
                    }}
                    className="text-sm text-coffee-600 hover:text-coffee-800 underline"
                >
                    {isStaffLogin ? 'Customer? Continue as Guest' : 'Staff Member? Login here'}
                </button>
            </div>
        </div>
    );
};

export default Login;
