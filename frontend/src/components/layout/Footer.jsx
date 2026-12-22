import { ShieldCheck } from 'lucide-react';

export function Footer({ compact = false }) {
  return (
    <footer
      className={`border-t border-slate-200/80 bg-white ${
        compact ? 'py-4 px-4 sm:px-8' : 'py-8 px-4 sm:px-8'
      }`}
    >
      <div className="max-w-7xl mx-auto flex flex-col sm:flex-row items-center justify-between gap-3 text-xs text-slate-500">
        <div className="flex items-center gap-2">
          <div className="w-5 h-5 rounded-md bg-[#101828] flex items-center justify-center text-white">
            <ShieldCheck className="w-3.5 h-3.5" />
          </div>
          <span className="font-semibold text-[#101828]">ClassRescue</span>
          <span className="hidden sm:inline text-slate-300">|</span>
          <span className="hidden sm:inline">AIgnite 2026 • ACES, Dept. of Computer Engineering, JSPM&apos;s RSCOE</span>
        </div>
        <div className="font-semibold text-slate-700 tracking-tight">
          Created by <span className="text-indigo-600">Yash Marathe</span> | SY A
        </div>
      </div>
    </footer>
  );
}
