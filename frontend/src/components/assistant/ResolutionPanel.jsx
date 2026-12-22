import {
  CheckCircle2,
  AlertTriangle,
  XCircle,
  ArrowRight,
  ShieldCheck,
  HelpCircle,
  Info,
} from 'lucide-react';
import { StatusBadge } from '../common/StatusBadge';
import { NoticeCard } from '../notices/NoticeCard';
import { formatRoomLabel } from '../../utils/formatters';
import { Link } from 'react-router-dom';

export function ResolutionPanel({ result, isPreview = false }) {
  if (!result) return null;

  const isClarification = result.status === 'NEEDS_CLARIFICATION' || result.needsClarification;
  const isNoImpact = result.status === 'NO_IMPACT';
  const isResolved = result.status === 'RESOLVED';
  const v = result.validationResult;

  return (
    <div className="space-y-4">
      {/* Status Banner */}
      <div
        className={`rounded-2xl border p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3 ${
          isClarification
            ? 'bg-amber-50 border-amber-200 text-amber-900'
            : isNoImpact
            ? 'bg-slate-50 border-slate-200 text-slate-800'
            : isResolved
            ? 'bg-emerald-50 border-emerald-200 text-emerald-950'
            : 'bg-red-50 border-red-200 text-red-900'
        }`}
      >
        <div className="flex items-start gap-3">
          {isClarification ? (
            <HelpCircle className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
          ) : isNoImpact ? (
            <Info className="w-5 h-5 text-slate-500 shrink-0 mt-0.5" />
          ) : isResolved ? (
            <CheckCircle2 className="w-5 h-5 text-emerald-600 shrink-0 mt-0.5" />
          ) : (
            <XCircle className="w-5 h-5 text-red-600 shrink-0 mt-0.5" />
          )}
          <div>
            <div className="flex flex-wrap items-center gap-2">
              <h4 className="text-sm font-bold">
                {isClarification
                  ? 'Clarification Required'
                  : isNoImpact
                  ? 'No Scheduled Lectures Affected'
                  : isResolved
                  ? isPreview
                    ? 'Valid Recovery Plan Ready'
                    : 'Timetable Successfully Rescued & Committed'
                  : 'Unable to Resolve Automatically'}
              </h4>
              <StatusBadge status={result.status} />
            </div>
            <p className="text-xs mt-1 leading-relaxed opacity-90">
              {result.clarificationMessage || result.summary}
            </p>
          </div>
        </div>

        {!isPreview && result.applied && (
          <Link to="/timetable" className="btn-navy !py-2 !px-3.5 !text-xs shrink-0">
            View Live Timetable
            <ArrowRight className="w-3.5 h-3.5" />
          </Link>
        )}
      </div>

      {/* Affected Sessions & Proposals */}
      {result.proposals?.length > 0 && (
        <div className="space-y-3">
          <div className="text-xs font-bold uppercase tracking-wider text-slate-500">
            Affected Sessions &amp; Scheduling Decisions ({result.proposals.length})
          </div>
          {result.proposals.map((p) => (
            <div
              key={p.sessionId}
              className={`rounded-2xl border p-4 bg-white shadow-sm ${
                p.resolvable ? 'border-emerald-200' : 'border-red-200'
              }`}
            >
              <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-slate-100">
                <div>
                  <span className="inline-flex px-2 py-0.5 rounded-md bg-slate-100 text-xs font-bold text-[#101828] mr-2">
                    {p.classGroup}
                  </span>
                  <span className="font-bold text-sm text-[#101828]">{p.subject}</span>
                </div>
                <div className="flex items-center gap-1.5 text-xs">
                  {p.resolvable ? (
                    <span className="inline-flex items-center gap-1 font-semibold text-emerald-700 bg-emerald-50 border border-emerald-200 px-2.5 py-0.5 rounded-full">
                      <CheckCircle2 className="w-3.5 h-3.5" />
                      {p.applied ? 'Applied Atomically' : 'Valid Proposal'}
                    </span>
                  ) : (
                    <span className="inline-flex items-center gap-1 font-semibold text-red-700 bg-red-50 border border-red-200 px-2.5 py-0.5 rounded-full">
                      <AlertTriangle className="w-3.5 h-3.5" />
                      Unresolved
                    </span>
                  )}
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-[1fr_auto_1fr] gap-3 items-center py-3">
                <div className="rounded-xl bg-amber-50/70 border border-amber-200/80 p-3 text-xs">
                  <div className="text-[10px] font-bold uppercase tracking-wider text-amber-700">
                    Affected Original
                  </div>
                  <div className="font-bold text-[#101828] mt-1">{p.originalTimeSlot?.label}</div>
                  <div className="text-slate-600 mt-0.5">
                    {p.originalFaculty} • {formatRoomLabel(p.originalRoom, p.requiredRoomType)}
                  </div>
                  <div className="text-amber-800 text-[11px] mt-1">{p.disruptionReason}</div>
                </div>

                <ArrowRight className="w-4 h-4 text-slate-400 mx-auto hidden md:block" />

                {p.resolvable ? (
                  <div className="rounded-xl bg-emerald-50/70 border border-emerald-200 p-3 text-xs">
                    <div className="text-[10px] font-bold uppercase tracking-wider text-emerald-700">
                      Replacement Assigned
                    </div>
                    <div className="font-bold text-[#101828] mt-1">{p.proposedTimeSlot?.label}</div>
                    <div className="text-emerald-900 font-semibold mt-0.5">
                      {p.proposedFaculty} • {formatRoomLabel(p.proposedRoom, p.requiredRoomType)}
                    </div>
                    <div className="text-emerald-700 text-[11px] mt-1">
                      {p.requiredRoomType === 'LAB' ? 'Lab compatibility verified' : 'Classroom slot verified'}
                    </div>
                  </div>
                ) : (
                  <div className="rounded-xl bg-red-50/70 border border-red-200 p-3 text-xs">
                    <div className="text-[10px] font-bold uppercase tracking-wider text-red-700">
                      No Valid Replacement
                    </div>
                    <p className="text-red-800 mt-1 leading-relaxed">{p.unresolvedReason}</p>
                  </div>
                )}
              </div>

              {p.explanation && (
                <div className="rounded-xl bg-slate-50 border border-slate-200/70 px-3.5 py-2.5 text-xs text-slate-700 leading-relaxed">
                  <strong className="text-[#101828]">Why this decision:</strong> {p.explanation}
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {/* 3-Level Clash Validation Summary */}
      {v && (
        <div className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
          <div className="flex items-center justify-between mb-3">
            <div className="flex items-center gap-2 text-xs font-bold text-[#101828]">
              <ShieldCheck className={`w-4 h-4 ${v.valid ? 'text-emerald-600' : 'text-red-600'}`} />
              <span>Independent Three-Level Clash Validation</span>
            </div>
            <span className={`text-[11px] font-bold ${v.valid ? 'text-emerald-700' : 'text-red-700'}`}>
              {v.valid ? 'ALL CHECKS PASSED' : 'CONFLICTS DETECTED'}
            </span>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-5 gap-2 text-[11px]">
            {[
              { label: 'Teacher Clash', ok: v.teacherCheckPassed },
              { label: 'Class Clash', ok: v.classCheckPassed },
              { label: 'Room Clash', ok: v.roomCheckPassed },
              { label: 'Lab Rule', ok: v.labCompatibilityPassed },
              { label: 'Availability', ok: v.availabilityPassed },
            ].map((chk) => (
              <div
                key={chk.label}
                className={`flex items-center justify-center gap-1.5 py-2 px-2.5 rounded-xl font-semibold border ${
                  chk.ok
                    ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
                    : 'bg-red-50 text-red-700 border-red-200'
                }`}
              >
                {chk.ok ? <CheckCircle2 className="w-3.5 h-3.5" /> : <XCircle className="w-3.5 h-3.5" />}
                <span>{chk.label}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Student Notices (ONLY shown for committed/applied changes) */}
      {!isPreview && result.applied && result.notices?.length > 0 && (
        <div className="space-y-3">
          <div className="text-xs font-bold uppercase tracking-wider text-slate-500">
            Generated Student Notices ({result.notices.length})
          </div>
          {result.notices.map((notice) => (
            <NoticeCard key={notice.id} notice={notice} />
          ))}
        </div>
      )}
    </div>
  );
}
