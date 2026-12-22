import { useState } from 'react';
import { Copy, Check, Megaphone } from 'lucide-react';

export function NoticeCard({ notice }) {
  const [copied, setCopied] = useState(false);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(notice.message);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch {
      const textarea = document.createElement('textarea');
      textarea.value = notice.message;
      document.body.appendChild(textarea);
      textarea.select();
      document.execCommand('copy');
      document.body.removeChild(textarea);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  };

  return (
    <div className="rounded-2xl border border-indigo-200/80 bg-gradient-to-br from-indigo-50/60 via-white to-blue-50/40 p-4 shadow-sm">
      <div className="flex items-start justify-between gap-3">
        <div className="flex items-center gap-2">
          <div className="w-8 h-8 rounded-xl bg-indigo-600 text-white flex items-center justify-center shrink-0">
            <Megaphone className="w-4 h-4" />
          </div>
          <div>
            <div className="text-xs font-bold text-[#101828]">
              Student Notice • {notice.classGroup}
            </div>
            <div className="text-[11px] text-slate-500">{notice.subject}</div>
          </div>
        </div>
        <button
          onClick={handleCopy}
          className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold transition-all border ${
            copied
              ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
              : 'bg-white text-slate-700 border-slate-200 hover:bg-slate-50'
          }`}
        >
          {copied ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
          {copied ? 'Copied!' : 'Copy Notice'}
        </button>
      </div>

      <p className="mt-3 text-sm text-[#101828] bg-white rounded-xl border border-slate-200/70 px-4 py-3 leading-relaxed font-medium">
        {notice.message}
      </p>

      {(notice.originalSummary || notice.updatedSummary) && (
        <div className="mt-2.5 flex flex-wrap items-center gap-2 text-[11px] text-slate-500">
          <span className="line-through">{notice.originalSummary}</span>
          <span>→</span>
          <span className="font-semibold text-emerald-700">{notice.updatedSummary}</span>
        </div>
      )}
    </div>
  );
}
