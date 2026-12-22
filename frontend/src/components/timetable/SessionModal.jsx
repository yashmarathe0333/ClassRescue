import { Modal } from '../common/Modal';
import { StatusBadge } from '../common/StatusBadge';
import { formatRoomLabel } from '../../utils/formatters';
import { ArrowRight, FlaskConical, BookOpen, CheckCircle2 } from 'lucide-react';

export function SessionModal({ session, open, onClose }) {
  if (!session) return null;

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={`${session.classGroup} — ${session.subject}`}
      subtitle={session.requiredRoomType === 'LAB' ? 'Laboratory Session' : 'Classroom Lecture'}
    >
      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <div className="inline-flex items-center gap-2 text-xs font-semibold text-slate-600">
            {session.requiredRoomType === 'LAB' ? (
              <FlaskConical className="w-4 h-4 text-indigo-600" />
            ) : (
              <BookOpen className="w-4 h-4 text-blue-600" />
            )}
            <span>{session.requiredRoomType === 'LAB' ? 'Requires compatible LAB' : 'Standard Classroom'}</span>
          </div>
          <StatusBadge status={session.modified ? 'RESOLVED' : session.status} label={session.modified ? 'Rescued / Updated' : 'Scheduled'} />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <div className="rounded-xl bg-slate-50 border border-slate-200 p-3.5">
            <div className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">
              Original Schedule
            </div>
            <div className="mt-2 space-y-1 text-sm text-slate-700">
              <div><span className="text-slate-400">Time:</span> <strong>{session.originalTimeSlot?.label || session.timeSlot?.label}</strong></div>
              <div><span className="text-slate-400">Faculty:</span> <strong>{session.originalFaculty || session.faculty}</strong></div>
              <div><span className="text-slate-400">Venue:</span> <strong>{formatRoomLabel(session.originalRoom || session.room, session.requiredRoomType)}</strong></div>
            </div>
          </div>

          <div className={`rounded-xl border p-3.5 ${session.modified ? 'bg-emerald-50 border-emerald-200' : 'bg-indigo-50/40 border-indigo-100'}`}>
            <div className="text-[11px] font-semibold uppercase tracking-wider text-slate-500 flex items-center gap-1">
              <ArrowRight className="w-3 h-3" />
              <span>Current Schedule</span>
            </div>
            <div className="mt-2 space-y-1 text-sm text-[#101828]">
              <div><span className="text-slate-500">Time:</span> <strong>{session.timeSlot?.label}</strong></div>
              <div><span className="text-slate-500">Faculty:</span> <strong>{session.faculty}</strong></div>
              <div><span className="text-slate-500">Venue:</span> <strong>{formatRoomLabel(session.room, session.requiredRoomType)}</strong></div>
            </div>
          </div>
        </div>

        {session.changeReason && (
          <div className="rounded-xl bg-emerald-50/70 border border-emerald-200 p-4 text-xs text-emerald-900 leading-relaxed flex gap-2.5">
            <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0 mt-0.5" />
            <div>
              <div className="font-bold mb-1">Recovery Explanation</div>
              <p>{session.changeReason}</p>
            </div>
          </div>
        )}
      </div>
    </Modal>
  );
}
