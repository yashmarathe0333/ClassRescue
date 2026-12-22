import { useState } from 'react';
import { motion } from 'framer-motion';
import { FlaskConical, User, DoorOpen, ArrowRight, Sparkles, Clock } from 'lucide-react';
import { formatRoomLabel } from '../../utils/formatters';

export function TimetableGrid({
  sessions = [],
  originalSessions = [],
  timeSlots = [],
  classGroups = [],
  viewMode = 'grid', // 'grid' | 'table'
  showComparison = false,
  onSelectSession,
}) {
  const [hoveredId, setHoveredId] = useState(null);

  const getSessionCardStyle = (session) => {
    if (session.status === 'UNRESOLVED') {
      return 'bg-red-50/90 border-red-300 ring-1 ring-red-200/70';
    }
    if (session.status === 'AFFECTED') {
      return 'bg-amber-50/90 border-amber-300 ring-1 ring-amber-200/70';
    }
    if (session.modified && session.status === 'RESOLVED') {
      return 'bg-emerald-50/85 border-emerald-300 ring-1 ring-emerald-200/70';
    }
    if (session.modified) {
      return 'bg-blue-50/90 border-blue-300 ring-1 ring-blue-200/70';
    }
    return 'bg-white border-slate-200 hover:border-indigo-300';
  };

  const getBadgeStyle = (session) => {
    if (session.status === 'UNRESOLVED') return 'bg-red-100 text-red-700';
    if (session.status === 'AFFECTED') return 'bg-amber-100 text-amber-800';
    if (session.modified && session.status === 'RESOLVED') return 'bg-emerald-100 text-emerald-700';
    if (session.modified) return 'bg-blue-100 text-blue-700';
    return 'bg-slate-100 text-slate-600';
  };

  const displaySessions = showComparison ? originalSessions : sessions;

  if (viewMode === 'table') {
    return (
      <div className="overflow-x-auto">
        <table className="w-full text-sm text-left">
          <thead>
            <tr className="border-b border-slate-200 bg-slate-50/80 text-xs font-semibold uppercase tracking-wider text-slate-500">
              <th className="py-3 px-4">Time</th>
              <th className="py-3 px-4">Class</th>
              <th className="py-3 px-4">Subject</th>
              <th className="py-3 px-4">Faculty</th>
              <th className="py-3 px-4">Room / Lab</th>
              <th className="py-3 px-4">Status</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {displaySessions.map((s) => (
              <tr
                key={s.id}
                onClick={() => onSelectSession?.(s)}
                className={`cursor-pointer transition-colors ${
                  s.modified && !showComparison
                    ? 'bg-emerald-50/40 hover:bg-emerald-50/80'
                    : 'hover:bg-slate-50'
                }`}
              >
                <td className="py-3.5 px-4 font-mono text-xs font-semibold text-slate-700 whitespace-nowrap">
                  {s.timeSlot?.label}
                  {s.modified && !showComparison && s.originalTimeSlot?.label !== s.timeSlot?.label && (
                    <div className="text-[10px] text-slate-400 line-through font-normal mt-0.5">
                      {s.originalTimeSlot?.label}
                    </div>
                  )}
                </td>
                <td className="py-3.5 px-4">
                  <span className="inline-flex px-2 py-0.5 rounded-md bg-slate-100 text-xs font-bold text-[#101828]">
                    {s.classGroup}
                  </span>
                </td>
                <td className="py-3.5 px-4">
                  <div className="flex items-center gap-2 font-semibold text-[#101828]">
                    {s.requiredRoomType === 'LAB' && (
                      <FlaskConical className="w-3.5 h-3.5 text-indigo-500 shrink-0" />
                    )}
                    <span>{s.subject}</span>
                  </div>
                </td>
                <td className="py-3.5 px-4">
                  <span className={s.modified && !showComparison && s.originalFaculty !== s.faculty ? 'font-bold text-emerald-700' : 'text-slate-700'}>
                    {s.faculty}
                  </span>
                  {s.modified && !showComparison && s.originalFaculty !== s.faculty && (
                    <span className="ml-1.5 text-[11px] text-slate-400 line-through">
                      {s.originalFaculty}
                    </span>
                  )}
                </td>
                <td className="py-3.5 px-4">
                  <span className={s.modified && !showComparison && s.originalRoom !== s.room ? 'font-bold text-emerald-700' : 'text-slate-700'}>
                    {formatRoomLabel(s.room, s.requiredRoomType)}
                  </span>
                  {s.modified && !showComparison && s.originalRoom !== s.room && (
                    <span className="ml-1.5 text-[11px] text-slate-400 line-through">
                      {formatRoomLabel(s.originalRoom, s.requiredRoomType)}
                    </span>
                  )}
                </td>
                <td className="py-3.5 px-4">
                  {showComparison ? (
                    <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-semibold bg-slate-100 text-slate-600">
                      Original
                    </span>
                  ) : s.modified ? (
                    <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[11px] font-semibold bg-emerald-100 text-emerald-700">
                      <Sparkles className="w-3 h-3" />
                      Rescued
                    </span>
                  ) : (
                    <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-semibold bg-slate-100 text-slate-600">
                      Normal
                    </span>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    );
  }

  return (
    <div className="overflow-x-auto pb-2">
      <div className="min-w-[600px]">
        {/* Column headers */}
        <div
          className="grid gap-3 mb-3"
          style={{ gridTemplateColumns: `120px repeat(${Math.max(1, classGroups.length)}, minmax(0, 1fr))` }}
        >
          <div className="flex items-center gap-1.5 px-3 py-2 text-xs font-semibold uppercase tracking-wider text-slate-400">
            <Clock className="w-3.5 h-3.5" />
            <span>Period</span>
          </div>
          {classGroups.map((cg) => (
            <div
              key={cg}
              className="px-4 py-2.5 rounded-xl bg-[#101828] text-white text-xs font-bold tracking-wide text-center shadow-sm"
            >
              {cg}
            </div>
          ))}
        </div>

        {/* Rows by Time Slot */}
        <div className="space-y-3">
          {timeSlots.map((slotLabel) => (
            <div
              key={slotLabel}
              className="grid gap-3 items-stretch"
              style={{ gridTemplateColumns: `120px repeat(${Math.max(1, classGroups.length)}, minmax(0, 1fr))` }}
            >
              <div className="flex flex-col justify-center px-3 py-4 rounded-xl bg-slate-100/80 border border-slate-200/70 text-center">
                <span className="font-mono text-xs font-bold text-[#101828]">{slotLabel}</span>
              </div>

              {classGroups.map((cg) => {
                const cellSessions = displaySessions.filter(
                  (s) => s.classGroup === cg && s.timeSlot?.label === slotLabel
                );

                if (cellSessions.length === 0) {
                  return (
                    <div
                      key={`${slotLabel}-${cg}`}
                      className="rounded-2xl border border-dashed border-slate-200 bg-slate-50/50 flex items-center justify-center p-4 text-xs text-slate-400 font-medium"
                    >
                      Free Period
                    </div>
                  );
                }

                return (
                  <div key={`${slotLabel}-${cg}`} className="flex flex-col gap-2">
                    {cellSessions.map((session) => (
                      <motion.button
                        key={session.id}
                        layout
                        whileHover={{ y: -2 }}
                        onClick={() => onSelectSession?.(session)}
                        onMouseEnter={() => setHoveredId(session.id)}
                        onMouseLeave={() => setHoveredId(null)}
                        className={`text-left rounded-2xl border p-4 transition-all shadow-sm ${
                          showComparison ? 'bg-slate-50 border-slate-200' : getSessionCardStyle(session)
                        } ${hoveredId === session.id ? 'shadow-soft' : ''}`}
                      >
                        <div className="flex items-start justify-between gap-2">
                          <div className="flex items-center gap-1.5 font-bold text-sm text-[#101828]">
                            {session.requiredRoomType === 'LAB' && (
                              <FlaskConical className="w-4 h-4 text-indigo-600 shrink-0" />
                            )}
                            <span>{session.subject}</span>
                          </div>
                          <span
                            className={`text-[10px] font-bold uppercase tracking-wide px-2 py-0.5 rounded-full ${
                              showComparison ? 'bg-slate-200 text-slate-700' : getBadgeStyle(session)
                            }`}
                          >
                            {showComparison
                              ? 'Original'
                              : session.modified
                              ? 'Rescued'
                              : session.requiredRoomType === 'LAB'
                              ? 'Lab'
                              : 'Lecture'}
                          </span>
                        </div>

                        <div className="mt-3 space-y-1.5 text-xs text-slate-600">
                          <div className="flex items-center gap-2">
                            <User className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                            <span className={session.modified && !showComparison && session.originalFaculty !== session.faculty ? 'font-bold text-emerald-700' : 'font-medium'}>
                              {session.faculty}
                            </span>
                            {session.modified && !showComparison && session.originalFaculty !== session.faculty && (
                              <span className="inline-flex items-center gap-1 text-[10px] text-slate-400">
                                <span className="line-through">{session.originalFaculty}</span>
                                <ArrowRight className="w-2.5 h-2.5" />
                              </span>
                            )}
                          </div>
                          <div className="flex items-center gap-2">
                            <DoorOpen className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                            <span className={session.modified && !showComparison && session.originalRoom !== session.room ? 'font-bold text-emerald-700' : 'font-medium'}>
                              {formatRoomLabel(session.room, session.requiredRoomType)}
                            </span>
                            {session.modified && !showComparison && session.originalRoom !== session.room && (
                              <span className="text-[10px] text-slate-400 line-through">
                                {formatRoomLabel(session.originalRoom, session.requiredRoomType)}
                              </span>
                            )}
                          </div>
                        </div>

                        {session.modified && !showComparison && session.originalTimeSlot?.label !== session.timeSlot?.label && (
                          <div className="mt-2.5 pt-2 border-t border-emerald-200/80 text-[11px] font-medium text-emerald-700 flex items-center gap-1.5">
                            <Clock className="w-3 h-3" />
                            <span>Shifted from {session.originalTimeSlot?.label}</span>
                          </div>
                        )}
                      </motion.button>
                    ))}
                  </div>
                );
              })}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
