import { NavLink, Link } from 'react-router-dom';
import {
  LayoutDashboard,
  CalendarClock,
  Sparkles,
  History,
  Info,
  ShieldCheck,
  ExternalLink,
} from 'lucide-react';

export const NAV_ITEMS = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/timetable', label: 'Live Timetable', icon: CalendarClock },
  { to: '/assistant', label: 'AI Assistant', icon: Sparkles },
  { to: '/history', label: 'Disruption History', icon: History },
  { to: '/about', label: 'About ClassRescue', icon: Info },
];

export function Sidebar({ health }) {
  return (
    <aside className="hidden lg:flex lg:flex-col lg:w-64 lg:fixed lg:inset-y-0 bg-[#101828] text-slate-300 border-r border-slate-800/80 z-30">
      {/* Brand */}
      <Link
        to="/"
        className="flex items-center gap-3 px-6 h-16 border-b border-slate-800/80 hover:bg-white/[0.02] transition-colors"
      >
        <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-indigo-500 to-blue-500 flex items-center justify-center text-white shadow-sm">
          <ShieldCheck className="w-5 h-5" />
        </div>
        <div>
          <div className="text-sm font-bold text-white tracking-tight leading-none">
            ClassRescue
          </div>
          <div className="text-[11px] text-slate-400 mt-1">Timetable Recovery</div>
        </div>
      </Link>

      {/* Navigation */}
      <nav className="flex-1 px-3 py-5 space-y-1">
        <div className="px-3 mb-2 text-[10px] font-semibold uppercase tracking-wider text-slate-500">
          Workspace
        </div>
        {NAV_ITEMS.map(({ to, label, icon: Icon }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              `flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-sm font-medium transition-all duration-150 ${
                isActive
                  ? 'bg-indigo-600 text-white shadow-sm'
                  : 'text-slate-300 hover:text-white hover:bg-white/[0.06]'
              }`
            }
          >
            <Icon className="w-4 h-4 shrink-0" />
            <span>{label}</span>
          </NavLink>
        ))}
      </nav>

      {/* System Status Box */}
      <div className="p-4 border-t border-slate-800/80 space-y-3">
        <div className="rounded-xl bg-slate-900/90 border border-slate-800 p-3 space-y-2">
          <div className="flex items-center justify-between text-xs">
            <span className="text-slate-400 font-medium">Scheduler</span>
            <span className="inline-flex items-center gap-1.5 text-emerald-400 font-semibold">
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
              {health?.schedulingEngineOperational !== false ? 'Ready' : 'Offline'}
            </span>
          </div>
          <div className="flex items-center justify-between text-xs">
            <span className="text-slate-400 font-medium">AI Parser</span>
            <span
              className={`font-semibold ${
                health?.aiLive ? 'text-blue-400' : 'text-amber-400'
              }`}
            >
              {health?.aiLive ? 'Gemini Live' : 'Demo NLP'}
            </span>
          </div>
        </div>
        <Link
          to="/"
          className="flex items-center justify-between px-3 py-2 rounded-lg text-xs text-slate-400 hover:text-white hover:bg-white/[0.05] transition-colors"
        >
          <span>View Landing Page</span>
          <ExternalLink className="w-3.5 h-3.5" />
        </Link>
        <div className="px-3 text-[11px] text-slate-500 leading-relaxed">
          Created by <span className="text-slate-300 font-semibold">Yash Marathe</span> | SY A
        </div>
      </div>
    </aside>
  );
}
