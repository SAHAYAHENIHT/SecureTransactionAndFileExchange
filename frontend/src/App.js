import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import ProtectedRoute from './components/ProtectedRoute';
import Register from './pages/Register';
import Login from './pages/Login';
import Layout from './components/Layout';
import AdminDashboard from './pages/AdminDashboard';
import UserDashboard from './pages/UserDashboard';
import TransactionsPage from './pages/Transactions';
import FileManager from './components/FileManager';
import DownloadRequests from './components/DownloadRequests';
import MyDownloadRequests from './components/MyDownloadRequests';
import AuditLogs from './components/AuditLogs';
import ProfilePage from './pages/ProfilePage';
import UploadFilePage from './pages/UploadFilePage';
import SendFilePage from './pages/SendFilePage';

function App() {
  return (
    <Router>
      <Layout>
        <Routes>
          <Route path="/register" element={<Register />} />
          <Route path="/login" element={<Login />} />
          <Route path="/dashboard" element={<ProtectedRoute><UserDashboard /></ProtectedRoute>} />
          <Route path="/transactions" element={<ProtectedRoute><TransactionsPage /></ProtectedRoute>} />
          <Route path="/admin/dashboard" element={<ProtectedRoute><AdminDashboard /></ProtectedRoute>} />
          <Route path="/file-manager" element={<ProtectedRoute><FileManager /></ProtectedRoute>} />
          <Route path="/download-requests" element={<ProtectedRoute><DownloadRequests /></ProtectedRoute>} />
          <Route path="/my-download-requests" element={<ProtectedRoute><MyDownloadRequests /></ProtectedRoute>} />
          <Route path="/audit-logs" element={<ProtectedRoute><AuditLogs /></ProtectedRoute>} />
          <Route path="/profile" element={<ProtectedRoute><ProfilePage /></ProtectedRoute>} />
          <Route path="/upload-file" element={<ProtectedRoute><UploadFilePage /></ProtectedRoute>} />
          <Route path="/send-file" element={<ProtectedRoute><SendFilePage /></ProtectedRoute>} />
        </Routes>
      </Layout>
    </Router>
  );
}

export default App;
