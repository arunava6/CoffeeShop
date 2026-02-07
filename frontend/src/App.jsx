import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Navbar from './components/Navbar';
import Login from './components/Login';
import Register from './components/Register';
import CustomerDashboard from './components/CustomerDashboard';
import AdminDashboard from './components/AdminDashboard';
import QueueDashboard from './components/QueueDashboard';
import BaristaPanel from './components/BaristaPanel';
import MetricsDashboard from './components/MetricsDashboard';

const PrivateRoute = ({ children, roles }) => {
  const { user, loading } = useAuth();

  if (loading) return <div>Loading...</div>;

  if (!user) {
    return <Navigate to="/login" />;
  }

  if (roles && !roles.includes(user.role)) {
    return <Navigate to="/" />;
  }

  return children;
};

function App() {
  return (
    <AuthProvider>
      <Router>
        <div className="min-h-screen bg-coffee-50">
          <Navbar />
          <div className="container mx-auto px-4 py-8">
            <Routes>
              <Route path="/login" element={<Login />} />
              <Route path="/register" element={<Register />} />

              <Route path="/customer" element={
                <PrivateRoute roles={['CUSTOMER']}>
                  <CustomerDashboard />
                </PrivateRoute>
              } />

              <Route path="/admin" element={
                <PrivateRoute roles={['ADMIN', 'BARISTA']}>
                  <AdminDashboard />
                </PrivateRoute>
              } />

              <Route path="/queue" element={
                <PrivateRoute roles={['ADMIN', 'BARISTA', 'CUSTOMER']}>
                  <QueueDashboard />
                </PrivateRoute>
              } />

              <Route path="/baristas" element={
                <PrivateRoute roles={['ADMIN', 'BARISTA']}>
                  <BaristaPanel />
                </PrivateRoute>
              } />

              <Route path="/metrics" element={
                <PrivateRoute roles={['ADMIN']}>
                  <MetricsDashboard />
                </PrivateRoute>
              } />

              <Route path="/" element={<Navigate to="/login" />} />
            </Routes>
          </div>
        </div>
      </Router>
    </AuthProvider>
  );
}

export default App;
