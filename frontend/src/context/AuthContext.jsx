import React, { createContext, useState, useContext, useEffect } from 'react';
import api from '../api/axios';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const token = localStorage.getItem('token');
        const username = localStorage.getItem('username');
        const role = localStorage.getItem('role');

        if (token && username && role) {
            setUser({ username, role, token });
        }
        setLoading(false);
    }, []);

    const login = async (username, password) => {
        try {
            const response = await api.post('/auth/login', { username, password });
            const { token, role, username: userDisplay } = response.data;

            localStorage.setItem('token', token);
            localStorage.setItem('username', userDisplay);
            localStorage.setItem('role', role);

            setUser({ username: userDisplay, role, token });
            return { success: true };
        } catch (error) {
            console.error("Login failed", error);
            return { success: false, message: "Invalid credentials" };
        }
    };

    const register = async (username, password, role) => {
        try {
            const response = await api.post('/auth/register', { username, password, role });
            const { token, role: resRole, username: resUser } = response.data;

            localStorage.setItem('token', token);
            localStorage.setItem('username', resUser);
            localStorage.setItem('role', resRole);

            setUser({ username: resUser, role: resRole, token });
            return { success: true };
        } catch (error) {
            console.error("Registration failed", error);
            return { success: false, message: "Registration failed" };
        }
    };

    const guestLogin = async (username) => {
        try {
            const response = await api.post('/auth/guest', { username });
            const { token, role, username: userDisplay } = response.data;

            localStorage.setItem('token', token);
            localStorage.setItem('username', userDisplay);
            localStorage.setItem('role', role);

            setUser({ username: userDisplay, role, token });
            return { success: true };
        } catch (error) {
            console.error("Guest login failed", error);
            if (error.response && error.response.status === 403) {
                return { success: false, message: "Staff members must use Password Login" };
            }
            return { success: false, message: "Login failed" };
        }
    };

    const logout = () => {
        localStorage.removeItem('token');
        localStorage.removeItem('username');
        localStorage.removeItem('role');
        setUser(null);
    };

    return (
        <AuthContext.Provider value={{ user, login, register, guestLogin, logout, loading }}>
            {!loading && children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => useContext(AuthContext);
