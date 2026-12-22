import { useState } from 'react';
import { History as HistoryIcon, Trash2, Sparkles } from 'lucide-react';
import { Link } from 'react-router-dom';
import { AppLayout } from '../components/layout/AppLayout';
import { HistoryCard } from '../components/disruptions/HistoryCard';
import { EmptyState } from '../components/common/EmptyState';
import { Modal } from '../components/common/Modal';
import { api } from '../services/api';
import { useToast } from '../components/common/Toast';

export default function History({
  history,
  timetable,
  health,
  backendError,
  onRefresh,
  onUndo,
  onReset,
  busy,
}) {
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [clearing, setClearing] = useState(false);
  const { showToast } = useToast();

  const handleClear = async () => {
    setClearing(true);
    try {
      await api.clearHistory();
      showToast('Disruption history cleared.', 'success');
      setConfirmOpen(false);
      await onRefresh();
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setClearing(false);
    }
  };

  return (
    <AppLayout
      title="Disruption History"
      subtitle="Full audit trail of parsed disruptions, conflict checks, updates, and student notices"
      health={health}
      backendError={backendError}
      canUndo={timetable?.canUndo}
      onUndo={onUndo}
      onReset={onReset}
      busy={busy}
      actions={
        history?.length > 0 && (
          <button
            onClick={() => setConfirmOpen(true)}
            className="btn-secondary !py-1.5 !px-3 !text-xs text-red-600 hover:bg-red-50 hover:border-red-200"
          >
            <Trash2 className="w-3.5 h-3.5" />
            <span className="hidden sm:inline">Clear History</span>
          </button>
        )
      }
    >
      {(!history || history.length === 0) ? (
        <div className="card">
          <EmptyState
            icon={HistoryIcon}
            title="No disruption records yet"
            description="Process a disruption in the AI Assistant to build an explainable audit timeline with before/after schedule snapshots."
            action={
              <Link to="/assistant" className="btn-primary">
                <Sparkles className="w-4 h-4" />
                Open AI Assistant
              </Link>
            }
          />
        </div>
      ) : (
        <div className="max-w-4xl">
          {history.map((record) => (
            <HistoryCard key={record.id} record={record} />
          ))}
        </div>
      )}

      <Modal
        open={confirmOpen}
        onClose={() => setConfirmOpen(false)}
        title="Clear Disruption History?"
        subtitle="This removes the audit timeline log. Your current live timetable remains unchanged."
        maxWidth="max-w-md"
      >
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={() => setConfirmOpen(false)} className="btn-secondary">Cancel</button>
          <button
            onClick={handleClear}
            disabled={clearing}
            className="inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl bg-red-600 text-white text-sm font-semibold hover:bg-red-700 disabled:opacity-50"
          >
            {clearing ? 'Clearing...' : 'Yes, Clear History'}
          </button>
        </div>
      </Modal>
    </AppLayout>
  );
}
