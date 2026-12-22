import { Cpu, Code2 } from 'lucide-react';
import { formatShortTime } from '../../utils/formatters';

export function ParsedIntentCard({ parsed }) {
  if (!parsed) return null;

  const jsonPreview = {
    resourceType: parsed.resourceType || null,
    resourceName: parsed.resourceName || null,
    disruptionType: parsed.disruptionType || 'UNKNOWN',
    startTime: parsed.startTime || null,
    endTime: parsed.endTime || null,
    scope: parsed.scope || null,
    confidence: parsed.confidence || 'LOW',
  };

  return (
    <div className="rounded-2xl border border-slate-200 bg-white overflow-hidden shadow-sm">
      <div className="px-4 py-3 bg-slate-50 border-b border-slate-200/80 flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2 text-xs font-bold text-[#101828]">
          <Cpu className="w-4 h-4 text-indigo-600" />
          <span>Structured Intent Extracted</span>
        </div>
        <span
          className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold border ${
            parsed.aiSource === 'GEMINI_API'
              ? 'bg-blue-50 text-blue-700 border-blue-200'
              : 'bg-amber-50 text-amber-700 border-amber-200'
          }`}
        >
          {parsed.aiModeLabel || 'Demo AI Mode – Rule-based language understanding'}
        </span>
      </div>

      <div className="p-4 grid grid-cols-1 md:grid-cols-2 gap-4">
        <div className="grid grid-cols-2 gap-2.5 text-xs">
          <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-100">
            <div className="text-slate-400 font-medium">Resource Type</div>
            <div className="font-bold text-[#101828] mt-0.5">{parsed.resourceType || '—'}</div>
          </div>
          <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-100">
            <div className="text-slate-400 font-medium">Resource Name</div>
            <div className="font-bold text-[#101828] mt-0.5">{parsed.resourceName || '—'}</div>
          </div>
          <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-100">
            <div className="text-slate-400 font-medium">Start Time</div>
            <div className="font-bold text-[#101828] mt-0.5">{formatShortTime(parsed.startTime)}</div>
          </div>
          <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-100">
            <div className="text-slate-400 font-medium">Scope</div>
            <div className="font-bold text-[#101828] mt-0.5">{parsed.scope || '—'}</div>
          </div>
        </div>

        <div className="rounded-xl bg-[#0F172A] text-slate-200 p-3 font-mono text-[11px] leading-relaxed overflow-x-auto">
          <div className="flex items-center gap-1.5 text-slate-400 text-[10px] uppercase tracking-wider mb-1.5">
            <Code2 className="w-3 h-3" />
            <span>JSON Output</span>
          </div>
          <pre className="whitespace-pre">{JSON.stringify(jsonPreview, null, 2)}</pre>
        </div>
      </div>
    </div>
  );
}
