import { ChevronDown, ChevronUp, ArrowRight, Clock, ShieldCheck } from 'lucide-react';
import { useState } from 'react';
import { StatusBadge } from '../common/StatusBadge';
import { NoticeCard } from '../notices/NoticeCard';
import { formatRoomLabel, formatTimeStamp } from '../../utils/formatters';

export function HistoryCard({ record }) {
  const [expanded, setExpanded] = useState(false);

  return (
    <div className="relative pl-6 sm:pl-8 pb-6 border-l-2 border-slate-200 last:pb-0 last:border-l-transparent">
      <span
        className={`absolute -left-[9px] top-1.5 w-4 h-4 rounded-full border-2 border-white shadow-sm ${
          record.status === 'RESOLVED'
            ? 'bg-emerald-500'
            : record.status === 'NO_IMPACT'
            ? 'bg-slate-400'
            : 'bg-red-500'
        }`}
      />

      <div className="card-hover overflow-hidden">
        <button
          onClick={() => setExpanded((e) => !e)}
          className="w-full text-left p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
        >
          <div className="min-w-0">
            <div className="flex flex-wrap items-center gap-2 mb-1.5">
              <StatusBadge status={record.status} />
              <span className="inline-flex items-center gap-1 text-xs text-slate-400">
                <Clock className="w-3 h-3" />
                {formatTimeStamp(record.timestamp)}
              </span>
              {record.parsedDisruption?.resourceName && (
                <span className="text-[11px] font-semibold px-2 py-0.5 rounded-md bg-indigo-50 text-indigo-700 border border-indigo-100">
                  {record.parsedDisruption.resourceType}: {record.parsedDisruption.resourceName}
                </span>
              )}
            </div>
            <h3 className="text-sm sm:text-base font-bold text-[#101828]">
              &ldquo;{record.rawMessage}&rdquo;
            </h3>
            <p className="text-xs text-slate-500 mt-1">{record.summary}</p>
          </div>
          <div className="flex items-center gap-2 text-xs font-semibold text-indigo-600 shrink-0">
            <span>{expanded ? 'Hide details' : 'Inspect'}</span>
            {expanded ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
          </div>
        </button>

        {expanded && (
          <div className="px-5 pb-5 pt-2 border-t border-slate-100 space-y-4">
            {record.proposals?.length > 0 && (
              <div className="space-y-2.5">
                {record.proposals.map((p) => (
                  <div key={p.sessionId} className="rounded-xl bg-slate-50 border border-slate-200/80 p-3.5 text-xs space-y-2">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <span className="font-bold text-[#101828]">
                        {p.classGroup} — {p.subject}
                      </span>
                      <span className="inline-flex items-center gap-1 text-slate-600 font-medium">
                        <span>
                          {p.originalTimeSlot?.label} ({p.originalFaculty}, {formatRoomLabel(p.originalRoom, p.requiredRoomType)})
                        </span>
                        {p.resolvable && (
                          <>
                            <ArrowRight className="w-3 h-3 text-emerald-600" />
                            <strong className="text-emerald-700">
                              {p.proposedTimeSlot?.label} ({p.proposedFaculty}, {formatRoomLabel(p.proposedRoom, p.requiredRoomType)})
                            </strong>
                          </>
                        )}
                      </span>
                    </div>
                    <p className="text-slate-600 leading-relaxed">
                      {p.explanation || p.unresolvedReason}
                    </p>
                  </div>
                ))}
              </div>
            )}

            {record.validationResult && (
              <div className="flex items-center gap-2 text-xs text-slate-600">
                <ShieldCheck className={`w-4 h-4 ${record.validationResult.valid ? 'text-emerald-600' : 'text-red-600'}`} />
                <span>{record.validationResult.summary}</span>
              </div>
            )}

            {record.notices?.length > 0 && (
              <div className="space-y-2">
                {record.notices.map((n) => (
                  <NoticeCard key={n.id} notice={n} />
                ))}
              </div>
            )}

            <div className="text-[11px] text-slate-400">
              AI Parser: {record.aiModeLabel}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
