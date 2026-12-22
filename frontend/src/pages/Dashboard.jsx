import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  CalendarClock,
  AlertTriangle,
  Users,
  DoorOpen,
  CheckCircle2,
  Sparkles,
  ArrowRight,
  ShieldCheck,
  History,
  Send,
} from 'lucide-react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
} from 'recharts';
import { AppLayout } from '../components/layout/AppLayout';
import { StatCard } from '../components/dashboard/StatCard';
import { ResourcePanel } from '../components/dashboard/ResourcePanel';
import { StatusBadge } from '../components/common/StatusBadge';
import { SkeletonCard } from '../components/common/LoadingSpinner';
import { formatRoomLabel, formatTimeStamp } from '../utils/formatters';

export default function Dashboard({
  timetable,
  summary,
  resources,
  history,
  health,
  loading,
  backendError,
  onUndo,
  onReset,
  busy,
}) {
  const [quickInput, setQuickInput] = useState('');
  const navigate = useNavigate();

  const handleQuickSubmit = (e) => {
    e.preventDefault();
    if (!quickInput.trim()) return;
    navigate(`/assistant?q=${encodeURIComponent(quickInput.trim())}`);
  };

  return (
    <AppLayout
      title="Coordinator Dashboard"
      subtitle="Real-time overview of scheduled lectures, resources, and recovery status"
      health={health}
      backendError={backendError}
      canUndo={timetable?.canUndo}
      onUndo={onUndo}
      onReset={onReset}
      busy={busy}
      actions={
        <Link to="/assistant" className="btn-primary !py-1.5 !px-3.5 !text-xs">
          <Sparkles className="w-3.5 h-3.5" />
          <span className="hidden sm:inline">Rescue Timetable</span>
        </Link>
      }
    >
      {/* Summary KPI Cards — calculated from real backend data */}
      <div className="grid grid-cols-2 lg:grid-cols-5 gap-4 mb-6">
        {loading || !summary ? (
          Array.from({ length: 5 }).map((_, i) => <SkeletonCard key={i} />)
        ) : (
          <>
            <StatCard
              label="Scheduled Lectures"
              value={summary.totalScheduledLectures}
              helper={summary.timetableValid ? '0 active clashes' : 'Needs review'}
              icon={CalendarClock}
              accent="navy"
              delay={0}
            />
            <StatCard
              label="Affected / Updated"
              value={summary.affectedLectures}
              helper={`${summary.modifiedLectures} session(s) rescued`}
              icon={AlertTriangle}
              accent="amber"
              delay={0.05}
            />
            <StatCard
              label="Available Faculty"
              value={summary.availableTeachers}
              helper={`With listed free slots (of ${summary.totalTeachers})`}
              icon={Users}
              accent="indigo"
              delay={0.1}
            />
            <StatCard
              label="Free Rooms & Labs"
              value={summary.availableRoomsAndLabs}
              helper={`Explicitly free (of ${summary.totalRoomsAndLabs})`}
              icon={DoorOpen}
              accent="blue"
              delay={0.15}
            />
            <div className="col-span-2 lg:col-span-1">
              <StatCard
                label="Resolved Disruptions"
                value={summary.resolvedDisruptions}
                helper={`${summary.totalDisruptions} total processed`}
                icon={CheckCircle2}
                accent="emerald"
                delay={0.2}
              />
            </div>
          </>
        )}
      </div>

      {/* Main Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Left Column */}
        <div className="lg:col-span-8 space-y-6">
          {/* Quick AI Disruption Assistant Input */}
          <div className="rounded-2xl bg-[#101828] text-white p-5 sm:p-6 shadow-soft relative overflow-hidden">
            <div className="absolute right-0 top-0 w-56 h-56 bg-indigo-500/20 rounded-full blur-3xl pointer-events-none" />
            <div className="relative">
              <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
                <div className="flex items-center gap-2 text-sm font-bold">
                  <Sparkles className="w-4 h-4 text-blue-400" />
                  <span>AI Disruption Assistant</span>
                </div>
                <span className="text-[11px] font-medium px-2.5 py-0.5 rounded-full bg-white/10 text-slate-200 border border-white/10">
                  {health?.aiModeLabel || 'Demo AI Mode – Rule-based language understanding'}
                </span>
              </div>
              <form onSubmit={handleQuickSubmit} className="flex flex-col sm:flex-row gap-2.5">
                <input
                  type="text"
                  value={quickInput}
                  onChange={(e) => setQuickInput(e.target.value)}
                  placeholder='e.g. "Patil sir is on leave after 11." or "Lab 2 PCs are down today."'
                  className="flex-1 rounded-xl bg-white/10 border border-white/15 px-4 py-3 text-sm text-white placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-indigo-400/50"
                />
                <button type="submit" className="btn-primary !bg-indigo-500 hover:!bg-indigo-400 !py-3 !px-5 shrink-0">
                  <Send className="w-4 h-4" />
                  Analyze &amp; Rescue
                </button>
              </form>
              <div className="flex flex-wrap gap-2 mt-3">
                {[
                  'Patil sir is on leave after 11.',
                  'Lab 2 PCs are down today.',
                  'Room 301 is unavailable from 10.',
                ].map((sample) => (
                  <button
                    key={sample}
                    type="button"
                    onClick={() => navigate(`/assistant?q=${encodeURIComponent(sample)}`)}
                    className="text-[11px] px-2.5 py-1 rounded-lg bg-white/5 hover:bg-white/15 text-slate-300 border border-white/10 transition-colors"
                  >
                    {sample}
                  </button>
                ))}
              </div>
            </div>
          </div>

          {/* Today's Timetable Preview */}
          <div className="card overflow-hidden">
            <div className="px-5 py-4 border-b border-slate-100 flex items-center justify-between gap-2">
              <div>
                <h2 className="text-sm font-bold text-[#101828]">Today&apos;s Timetable Preview</h2>
                <p className="text-xs text-slate-500">Live schedule synced with the Java scheduling engine</p>
              </div>
              <Link to="/timetable" className="btn-secondary !py-1.5 !px-3 !text-xs">
                Full Timetable
                <ArrowRight className="w-3.5 h-3.5" />
              </Link>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead>
                  <tr className="bg-slate-50/80 border-b border-slate-100 text-[11px] font-semibold uppercase tracking-wider text-slate-500">
                    <th className="py-2.5 px-5">Time</th>
                    <th className="py-2.5 px-4">Class</th>
                    <th className="py-2.5 px-4">Subject</th>
                    <th className="py-2.5 px-4">Faculty</th>
                    <th className="py-2.5 px-4">Room</th>
                    <th className="py-2.5 px-5 text-right">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {(timetable?.currentSessions || []).map((s) => (
                    <tr
                      key={s.id}
                      className={s.modified ? 'bg-emerald-50/50' : 'hover:bg-slate-50/70'}
                    >
                      <td className="py-3 px-5 font-mono text-xs font-semibold text-slate-700 whitespace-nowrap">
                        {s.timeSlot?.shortLabel}
                      </td>
                      <td className="py-3 px-4 font-bold text-xs text-[#101828]">{s.classGroup}</td>
                      <td className="py-3 px-4 text-xs font-semibold text-slate-800">{s.subject}</td>
                      <td className="py-3 px-4 text-xs text-slate-700">
                        <span className={s.modified && s.originalFaculty !== s.faculty ? 'font-bold text-emerald-700' : ''}>
                          {s.faculty}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-xs text-slate-700">
                        <span className={s.modified && s.originalRoom !== s.room ? 'font-bold text-emerald-700' : ''}>
                          {formatRoomLabel(s.room, s.requiredRoomType)}
                        </span>
                      </td>
                      <td className="py-3 px-5 text-right">
                        <StatusBadge
                          status={s.modified ? 'RESOLVED' : 'NORMAL'}
                          label={s.modified ? 'Rescued' : 'Active'}
                        />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          {/* Slot Activity Chart (Real Backend Metrics) */}
          {summary?.resourceUtilization && (
            <div className="card p-5">
              <div className="flex items-center justify-between mb-4">
                <div>
                  <h2 className="text-sm font-bold text-[#101828]">Sessions by Time Period</h2>
                  <p className="text-xs text-slate-500">Live count of scheduled vs. rescued lectures</p>
                </div>
              </div>
              <div className="h-52 w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={summary.resourceUtilization} barGap={6}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" vertical={false} />
                    <XAxis dataKey="label" tick={{ fontSize: 11, fill: '#64748B' }} axisLine={false} tickLine={false} />
                    <YAxis allowDecimals={false} tick={{ fontSize: 11, fill: '#64748B' }} axisLine={false} tickLine={false} />
                    <Tooltip
                      contentStyle={{
                        borderRadius: '12px',
                        border: '1px solid #E2E8F0',
                        fontSize: '12px',
                      }}
                    />
                    <Bar dataKey="scheduled" name="Scheduled" fill="#4F46E5" radius={[6, 6, 0, 0]} maxBarSize={42} />
                    <Bar dataKey="rescued" name="Rescued" fill="#10B981" radius={[6, 6, 0, 0]} maxBarSize={42} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>
          )}
        </div>

        {/* Right Column */}
        <div className="lg:col-span-4 space-y-6">
          {/* System Status */}
          <div className="card p-5 space-y-3">
            <div className="flex items-center gap-2 text-sm font-bold text-[#101828]">
              <ShieldCheck className="w-4 h-4 text-emerald-600" />
              <span>System Health</span>
            </div>
            <div className="space-y-2 text-xs">
              <div className="flex items-center justify-between py-2 px-3 rounded-xl bg-slate-50 border border-slate-100">
                <span className="text-slate-600">Scheduling Engine</span>
                <span className="inline-flex items-center gap-1.5 font-bold text-emerald-700">
                  <span className="w-2 h-2 rounded-full bg-emerald-500" />
                  Operational
                </span>
              </div>
              <div className="flex items-center justify-between py-2 px-3 rounded-xl bg-slate-50 border border-slate-100">
                <span className="text-slate-600">Clash Validation</span>
                <span className={`font-bold ${summary?.timetableValid !== false ? 'text-emerald-700' : 'text-red-600'}`}>
                  {summary?.timetableValid !== false ? '0 Conflicts' : 'Conflict Detected'}
                </span>
              </div>
              <div className="flex items-center justify-between py-2 px-3 rounded-xl bg-slate-50 border border-slate-100">
                <span className="text-slate-600">AI Service</span>
                <span className={`font-bold ${health?.aiLive ? 'text-blue-700' : 'text-amber-700'}`}>
                  {health?.aiLive ? 'Gemini Live' : 'Demo NLP Mode'}
                </span>
              </div>
            </div>
          </div>

          {/* Available Resources */}
          <div className="card p-5">
            <h2 className="text-sm font-bold text-[#101828] mb-3">Listed Resource Availability</h2>
            <ResourcePanel resources={resources} />
          </div>

          {/* Recent Disruption Activity */}
          <div className="card p-5">
            <div className="flex items-center justify-between mb-3">
              <h2 className="text-sm font-bold text-[#101828] flex items-center gap-2">
                <History className="w-4 h-4 text-slate-400" />
                Recent Disruptions
              </h2>
              <Link to="/history" className="text-xs font-semibold text-indigo-600 hover:underline">
                View all
              </Link>
            </div>
            {(!history || history.length === 0) ? (
              <p className="text-xs text-slate-500 py-4 text-center">
                No disruptions processed yet. Try the AI Assistant to run Official Scenario 1.
              </p>
            ) : (
              <div className="space-y-2.5">
                {history.slice(0, 3).map((item) => (
                  <div
                    key={item.id}
                    className="rounded-xl border border-slate-100 bg-slate-50/70 p-3 text-xs space-y-1"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <StatusBadge status={item.status} />
                      <span className="text-[10px] text-slate-400">{formatTimeStamp(item.timestamp)}</span>
                    </div>
                    <p className="font-semibold text-[#101828] line-clamp-1">&ldquo;{item.rawMessage}&rdquo;</p>
                    <p className="text-slate-500 line-clamp-2">{item.summary}</p>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </AppLayout>
  );
}
