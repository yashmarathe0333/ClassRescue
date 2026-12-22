import { User, DoorOpen, FlaskConical, AlertTriangle } from 'lucide-react';
import { formatShortTime } from '../../utils/formatters';

export function ResourcePanel({ resources }) {
  if (!resources) return null;

  const isMarkedUnavail = (name) =>
    (resources.activeUnavailabilities || []).some(
      (u) => u.resourceName?.toLowerCase() === name?.toLowerCase()
    );

  const groups = [
    { title: 'Faculty Availability', icon: User, items: resources.teachers || [] },
    { title: 'Classrooms', icon: DoorOpen, items: resources.rooms || [] },
    { title: 'Laboratories', icon: FlaskConical, items: resources.labs || [] },
  ];

  return (
    <div className="space-y-4">
      {groups.map(({ title, icon: Icon, items }) => (
        <div key={title}>
          <div className="flex items-center gap-2 text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
            <Icon className="w-3.5 h-3.5" />
            <span>{title}</span>
          </div>
          <div className="space-y-1.5">
            {items.map((r) => {
              const unavail = isMarkedUnavail(r.name);
              const freeText =
                r.freePeriods && r.freePeriods.length > 0
                  ? r.freePeriods
                      .map((fp) => `${formatShortTime(fp.startTime)}–${formatShortTime(fp.endTime)}`)
                      .join(', ')
                  : 'Unlisted (not assumed free)';
              return (
                <div
                  key={r.id}
                  className={`flex items-center justify-between gap-2 px-3 py-2 rounded-xl border text-xs ${
                    unavail
                      ? 'bg-amber-50/80 border-amber-200 text-amber-900'
                      : 'bg-slate-50/70 border-slate-200/70 text-slate-700'
                  }`}
                >
                  <div className="flex items-center gap-2 min-w-0">
                    <span className="font-semibold text-[#101828] truncate">{r.displayName}</span>
                    {unavail && <AlertTriangle className="w-3.5 h-3.5 text-amber-600 shrink-0" />}
                  </div>
                  <span
                    className={`font-medium shrink-0 ${
                      r.freePeriods?.length > 0 ? 'text-emerald-700' : 'text-slate-400 italic'
                    }`}
                  >
                    {unavail ? 'Disrupted' : freeText}
                  </span>
                </div>
              );
            })}
          </div>
        </div>
      ))}
    </div>
  );
}
