import { useState } from 'react';
import { Menu, RotateCcw, Undo2, Sparkles, WifiOff } from 'lucide-react';
import { Sidebar } from './Sidebar';
import { MobileNav } from './MobileNav';
import { Footer } from './Footer';

export function AppLayout({
  children,
  title,
  subtitle,
  health,
  backendError,
  canUndo,
  onUndo,
  onReset,
  busy,
  actions,
}) {
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <div className="min-h-screen flex bg-[#F8FAFC]">
      <Sidebar health={health} />
      <MobileNav open={mobileOpen} onClose={() => setMobileOpen(false)} />

      <div className="flex-1 lg:pl-64 flex flex-col min-w-0">
        {/* Top bar */}
        <header className="sticky top-0 z-20 h-16 bg-white/85 backdrop-blur-md border-b border-slate-200/80 px-4 sm:px-8 flex items-center justify-between gap-4">
          <div className="flex items-center gap-3 min-w-0">
            <button
              onClick={() => setMobileOpen(true)}
              className="lg:hidden p-2 -ml-2 rounded-xl text-slate-600 hover:bg-slate-100"
              aria-label="Open menu"
            >
              <Menu className="w-5 h-5" />
            </button>
            <div className="min-w-0">
              <h1 className="text-base sm:text-lg font-bold text-[#101828] truncate leading-tight">
                {title}
              </h1>
              {subtitle && (
                <p className="text-xs text-slate-500 truncate hidden sm:block">{subtitle}</p>
              )}
            </div>
          </div>

          <div className="flex items-center gap-2 shrink-0">
            {/* AI Mode indicator */}
            <div
              className={`hidden md:inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[11px] font-semibold border ${
                health?.aiLive
                  ? 'bg-blue-50 text-blue-700 border-blue-200'
                  : 'bg-amber-50 text-amber-700 border-amber-200'
              }`}
              title={health?.aiModeLabel || 'Demo AI Mode – Rule-based language understanding'}
            >
              <Sparkles className="w-3 h-3" />
              <span>{health?.aiLive ? 'Live AI Mode – Gemini API' : 'Demo AI Mode – Rule-based'}</span>
            </div>

            {onUndo && canUndo && (
              <button
                onClick={onUndo}
                disabled={busy}
                className="btn-secondary !py-1.5 !px-3 !text-xs"
                title="Undo last disruption change"
              >
                <Undo2 className="w-3.5 h-3.5" />
                <span className="hidden sm:inline">Undo</span>
              </button>
            )}

            {onReset && (
              <button
                onClick={onReset}
                disabled={busy}
                className="btn-secondary !py-1.5 !px-3 !text-xs"
                title="Reset timetable to official initial dataset"
              >
                <RotateCcw className="w-3.5 h-3.5" />
                <span className="hidden sm:inline">Reset Demo</span>
              </button>
            )}

            {actions}
          </div>
        </header>

        {/* Backend connection alert */}
        {backendError && (
          <div className="mx-4 sm:mx-8 mt-4 flex items-center gap-3 px-4 py-3 rounded-xl bg-red-50 border border-red-200 text-red-700 text-sm">
            <WifiOff className="w-4 h-4 shrink-0" />
            <span>{backendError}</span>
          </div>
        )}

        <main className="flex-1 px-4 sm:px-8 py-6 max-w-7xl w-full mx-auto">
          {children}
        </main>

        <Footer compact />
      </div>
    </div>
  );
}
