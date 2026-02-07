import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const Navbar = () => {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    return (
        <nav className="bg-coffee-800 text-white shadow-lg">
            <div className="container mx-auto px-4 py-3 flex justify-between items-center">
                <Link to="/" className="text-xl font-bold flex items-center gap-2">
                    ☕ Bean & Brew
                </Link>

                <div className="flex items-center gap-6">
                    {user ? (
                        <>
                            <span className="text-coffee-200">Welcome, {user.username}</span>
                            {user.role === 'CUSTOMER' && (
                                <Link to="/customer" className="hover:text-coffee-200">Menu</Link>
                            )}
                            {(user.role === 'ADMIN' || user.role === 'BARISTA') && (
                                <Link to="/admin" className="hover:text-coffee-200">Dashboard</Link>
                            )}
                            <Link to="/queue" className="hover:text-coffee-200">Queue</Link>
                            {(user.role === 'ADMIN' || user.role === 'BARISTA') && (
                                <Link to="/baristas" className="hover:text-coffee-200">Baristas</Link>
                            )}
                            {user.role === 'ADMIN' && (
                                <Link to="/metrics" className="hover:text-coffee-200">Metrics</Link>
                            )}
                            <button
                                onClick={handleLogout}
                                className="bg-coffee-600 px-4 py-1.5 rounded hover:bg-coffee-500 transition-colors text-sm"
                            >
                                Logout
                            </button>
                        </>
                    ) : (
                        <div className="flex gap-4">
                            <Link to="/login" className="bg-coffee-600 px-4 py-1.5 rounded hover:bg-coffee-500 transition-colors text-sm">Login / Start</Link>
                        </div>
                    )}
                </div>
            </div>
        </nav>
    );
};

export default Navbar;
