import { useCallback, useEffect, useState } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { ToastProvider, useToast } from './components/common/Toast';
import { api } from './services/api';
import LandingPage from './pages/LandingPage';
import Dashboard from './pages/Dashboard';
import Timetable from './pages/Timetable';
import Assistant from './pages/Assistant';
import History from './pages/History';
import About from './pages/About';

function AppRoutes() {
  const [timetable, setTimetable] = useState(null);
  const [summary, setSummary] = useState(null);
  const [resources, setResources] = useState(null);
  const [history, setHistory] = useState([]);
  const [health, setHealth] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [backendError, setBackendError] = useState('');
  const { showToast } = useToast();

  const refreshAll = useCallback(async (silent = false) => {
    if (!silent) setLoading(true);
    try {
      const [tt, sum, res, hist, hlth] = await Promise.all([
        api.getTimetable(),
        api.getSummary(),
        api.getResources(),
        api.getHistory(),
        api.getHealth(),
      ]);
      setTimetable(tt);
      setSummary(sum);
      setResources(res);
      setHistory(hist);
      setHealth(hlth);
      setBackendError('');
    } catch (err) {
      setBackendError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    refreshAll();
  }, [refreshAll]);

  const handleUndo = async () => {
    setBusy(true);
    try {
      const res = await api.undoTimetable();
      showToast(res.message, res.undone ? 'success' : 'error');
      await refreshAll(true);
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setBusy(false);
    }
  };

  const handleReset = async () => {
    setBusy(true);
    try {
      await api.resetDemo();
      showToast('Timetable reset to the official AIgnite 2026 sample dataset.', 'success');
      await refreshAll(true);
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setBusy(false);
    }
  };

  const sharedProps = {
    timetable,
    summary,
    resources,
    history,
    health,
    loading,
    busy,
    backendError,
    onRefresh: () => refreshAll(true),
    onUndo: handleUndo,
    onReset: handleReset,
  };

  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      <Route path="/dashboard" element={<Dashboard {...sharedProps} />} />
      <Route path="/timetable" element={<Timetable {...sharedProps} />} />
      <Route path="/assistant" element={<Assistant {...sharedProps} />} />
      <Route path="/history" element={<History {...sharedProps} />} />
      <Route path="/about" element={<About {...sharedProps} />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <ToastProvider>
      <BrowserRouter>
        <AppRoutes />
      </BrowserRouter>
    </ToastProvider>
  );
}
