import { useMemo, useState } from 'react';
import {
  LayoutGrid,
  List,
  Plus,
  ShieldCheck,
  AlertTriangle,
  GitCompare,
  Sparkles,
  Megaphone,
} from 'lucide-react';
import { Link } from 'react-router-dom';
import { AppLayout } from '../components/layout/AppLayout';
import { TimetableGrid } from '../components/timetable/TimetableGrid';
import { SessionModal } from '../components/timetable/SessionModal';
import { AddSessionModal } from '../components/timetable/AddSessionModal';
import { NoticeCard } from '../components/notices/NoticeCard';
import { Modal } from '../components/common/Modal';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { api } from '../services/api';
import { useToast } from '../components/common/Toast';

export default function Timetable({
  timetable,
  resources,
  health,
  loading,
  backendError,
  onRefresh,
  onUndo,
  onReset,
  busy,
}) {
  const [viewMode, setViewMode] = useState('grid');
  const [classFilter, setClassFilter] = useState('ALL');
  const [timeFilter, setTimeFilter] = useState('ALL');
  const [showOriginal, setShowOriginal] = useState(false);
  const [selectedSession, setSelectedSession] = useState(null);
  const [addOpen, setAddOpen] = useState(false);
  const [validating, setValidating] = useState(false);
  const [noticesOpen, setNoticesOpen] = useState(false);
  const [notices, setNotices] = useState([]);
  const [loadingNotices, setLoadingNotices] = useState(false);
  const { showToast } = useToast();

  const modifiedCount = useMemo(
    () => (timetable?.currentSessions || []).filter((s) => s.modified).length,
    [timetable]
  );

  const handleOpenNotices = async () => {
    setNoticesOpen(true);
    setLoadingNotices(true);
    try {
      const res = await api.generateNotices({});
      setNotices(res.notices || []);
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setLoadingNotices(false);
    }
  };

  const filteredSessions = useMemo(() => {
    const src = showOriginal ? timetable?.originalSessions || [] : timetable?.currentSessions || [];
    return src.filter((s) => {
      if (classFilter !== 'ALL' && s.classGroup !== classFilter) return false;
      if (timeFilter !== 'ALL' && s.timeSlot?.label !== timeFilter) return false;
      return true;
    });
  }, [timetable, classFilter, timeFilter, showOriginal]);

  const displayedClasses = useMemo(() => {
    if (classFilter !== 'ALL') return [classFilter];
    return timetable?.classGroups || [];
  }, [timetable, classFilter]);

  const displayedSlots = useMemo(() => {
    if (timeFilter !== 'ALL') return [timeFilter];
    return timetable?.timeSlots || [];
  }, [timetable, timeFilter]);

  const handleValidate = async () => {
    setValidating(true);
    try {
      const res = await api.validateTimetable();
      if (res.valid) {
        showToast('Validation passed: 0 teacher, class, or room clashes.', 'success');
      } else {
        showToast(res.summary, 'error');
      }
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setValidating(false);
    }
  };

  const handleAddSession = async (payload) => {
    await api.addSession(payload);
    showToast('Session validated and added to the timetable.', 'success');
    await onRefresh();
  };

  return (
    <AppLayout
      title="Live Timetable"
      subtitle="Interactive schedule with conflict indicators and original vs. rescued comparison"
      health={health}
      backendError={backendError}
      canUndo={timetable?.canUndo}
      onUndo={onUndo}
      onReset={onReset}
      busy={busy}
      actions={
        <button onClick={() => setAddOpen(true)} className="btn-primary !py-1.5 !px-3.5 !text-xs">
          <Plus className="w-3.5 h-3.5" />
          <span className="hidden sm:inline">Add Session</span>
        </button>
      }
    >
      {/* Validation status bar */}
      {timetable?.validationResult && (
        <div
          className={`mb-5 rounded-2xl border px-4 py-3 flex flex-col sm:flex-row sm:items-center justify-between gap-3 text-xs ${
            timetable.validationResult.valid
              ? 'bg-emerald-50/80 border-emerald-200 text-emerald-900'
              : 'bg-red-50 border-red-200 text-red-900'
          }`}
        >
          <div className="flex items-center gap-2.5">
            {timetable.validationResult.valid ? (
              <ShieldCheck className="w-4 h-4 text-emerald-600 shrink-0" />
            ) : (
              <AlertTriangle className="w-4 h-4 text-red-600 shrink-0" />
            )}
            <span className="font-medium">{timetable.validationResult.summary}</span>
          </div>
          <div className="flex flex-wrap items-center gap-2 shrink-0">
            {modifiedCount > 0 && (
              <button
                onClick={handleOpenNotices}
                className="btn-secondary !py-1.5 !px-3 !text-xs border-indigo-200 text-indigo-700 hover:bg-indigo-50"
              >
                <Megaphone className="w-3.5 h-3.5" />
                View Notices ({modifiedCount})
              </button>
            )}
            <button
              onClick={handleValidate}
              disabled={validating}
              className="btn-secondary !py-1.5 !px-3 !text-xs"
            >
              {validating ? 'Checking...' : 'Re-run Clash Check'}
            </button>
            <Link to="/assistant" className="btn-navy !py-1.5 !px-3 !text-xs">
              <Sparkles className="w-3.5 h-3.5" />
              Report Disruption
            </Link>
          </div>
        </div>
      )}

      {/* Controls & Filters */}
      <div className="card p-4 mb-5 flex flex-col lg:flex-row lg:items-center justify-between gap-4">
        <div className="flex flex-wrap items-center gap-2.5">
          <select
            value={classFilter}
            onChange={(e) => setClassFilter(e.target.value)}
            className="input-field !w-auto !py-2 !text-xs font-medium"
            aria-label="Filter by class"
          >
            <option value="ALL">All Classes</option>
            {(timetable?.classGroups || []).map((cg) => (
              <option key={cg} value={cg}>{cg}</option>
            ))}
          </select>

          <select
            value={timeFilter}
            onChange={(e) => setTimeFilter(e.target.value)}
            className="input-field !w-auto !py-2 !text-xs font-medium"
            aria-label="Filter by time period"
          >
            <option value="ALL">All Periods</option>
            {(timetable?.timeSlots || []).map((t) => (
              <option key={t} value={t}>{t}</option>
            ))}
          </select>

          <button
            onClick={() => setShowOriginal((v) => !v)}
            className={`inline-flex items-center gap-1.5 px-3 py-2 rounded-xl text-xs font-semibold border transition-all ${
              showOriginal
                ? 'bg-[#101828] text-white border-[#101828]'
                : 'bg-white text-slate-700 border-slate-200 hover:bg-slate-50'
            }`}
          >
            <GitCompare className="w-3.5 h-3.5" />
            <span>{showOriginal ? 'Viewing Original Baseline' : 'Compare Original'}</span>
          </button>
        </div>

        <div className="flex items-center gap-3 justify-between lg:justify-end">
          {/* Legend */}
          <div className="hidden sm:flex items-center gap-3 text-[11px] font-medium text-slate-500">
            <span className="inline-flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 rounded-full bg-slate-300" />
              Normal
            </span>
            <span className="inline-flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 rounded-full bg-blue-500" />
              Changed
            </span>
            <span className="inline-flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 rounded-full bg-amber-500" />
              Affected
            </span>
            <span className="inline-flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 rounded-full bg-emerald-500" />
              Resolved
            </span>
            <span className="inline-flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 rounded-full bg-red-500" />
              Unresolved
            </span>
          </div>

          {/* View switch */}
          <div className="inline-flex p-1 rounded-xl bg-slate-100 border border-slate-200/70">
            <button
              onClick={() => setViewMode('grid')}
              className={`p-1.5 rounded-lg transition-all ${
                viewMode === 'grid' ? 'bg-white shadow-sm text-[#101828]' : 'text-slate-500'
              }`}
              aria-label="Grid view"
            >
              <LayoutGrid className="w-4 h-4" />
            </button>
            <button
              onClick={() => setViewMode('table')}
              className={`p-1.5 rounded-lg transition-all ${
                viewMode === 'table' ? 'bg-white shadow-sm text-[#101828]' : 'text-slate-500'
              }`}
              aria-label="Table view"
            >
              <List className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>

      {/* Main Timetable Display */}
      <div className="card p-4 sm:p-6">
        {loading ? (
          <LoadingSpinner label="Loading live timetable..." />
        ) : (
          <TimetableGrid
            sessions={filteredSessions}
            originalSessions={filteredSessions}
            timeSlots={displayedSlots}
            classGroups={displayedClasses}
            viewMode={viewMode}
            showComparison={showOriginal}
            onSelectSession={setSelectedSession}
          />
        )}
      </div>

      {/* Active unavailabilities notice */}
      {timetable?.activeUnavailabilities?.length > 0 && (
        <div className="mt-5 card p-4">
          <div className="text-xs font-bold uppercase tracking-wider text-slate-500 mb-2">
            Active Disruption Constraints
          </div>
          <div className="flex flex-wrap gap-2">
            {timetable.activeUnavailabilities.map((u) => (
              <span
                key={u.id}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-amber-50 border border-amber-200 text-xs font-medium text-amber-900"
              >
                <AlertTriangle className="w-3.5 h-3.5 text-amber-600" />
                {u.reason}
              </span>
            ))}
          </div>
        </div>
      )}

      <SessionModal
        session={selectedSession}
        open={!!selectedSession}
        onClose={() => setSelectedSession(null)}
      />

      <AddSessionModal
        open={addOpen}
        onClose={() => setAddOpen(false)}
        resources={resources}
        onSubmit={handleAddSession}
      />

      <Modal
        open={noticesOpen}
        onClose={() => setNoticesOpen(false)}
        title="Committed Student Notices"
        subtitle="Generated strictly from validated timetable changes"
        maxWidth="max-w-xl"
      >
        {loadingNotices ? (
          <LoadingSpinner label="Generating notices..." />
        ) : notices.length === 0 ? (
          <p className="text-xs text-slate-500 text-center py-6">
            No modified sessions require student notices right now.
          </p>
        ) : (
          <div className="space-y-3">
            {notices.map((n) => (
              <NoticeCard key={n.id} notice={n} />
            ))}
          </div>
        )}
      </Modal>
    </AppLayout>
  );
}
