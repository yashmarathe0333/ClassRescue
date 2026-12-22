import { ShieldCheck, Cpu, Sparkles, Server, Layers, Award, Code2 } from 'lucide-react';
import { AppLayout } from '../components/layout/AppLayout';

export default function About({ timetable, health, backendError, onUndo, onReset, busy }) {
  return (
    <AppLayout
      title="About ClassRescue"
      subtitle="Architecture, scheduling philosophy, and AIgnite 2026 project attribution"
      health={health}
      backendError={backendError}
      canUndo={timetable?.canUndo}
      onUndo={onUndo}
      onReset={onReset}
      busy={busy}
    >
      <div className="max-w-4xl space-y-6">
        {/* Hero Attribution Card */}
        <div className="rounded-3xl bg-[#101828] text-white p-7 sm:p-9 shadow-elevated relative overflow-hidden">
          <div className="absolute -right-12 -top-12 w-64 h-64 bg-indigo-600/25 rounded-full blur-3xl pointer-events-none" />
          <div className="relative space-y-4">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-white/10 text-xs font-semibold text-blue-300 border border-white/10">
              <Award className="w-3.5 h-3.5" />
              AIgnite 2026 • ACES, Dept. of Computer Engineering, JSPM&apos;s RSCOE, Pune
            </div>
            <h2 className="text-3xl font-extrabold tracking-tight">ClassRescue</h2>
            <p className="text-slate-300 text-sm sm:text-base max-w-2xl leading-relaxed">
              An AI-powered intelligent timetable recovery system designed to replace manual
              panic during unexpected faculty leaves, classroom outages, and laboratory failures
              with instant, mathematically validated scheduling decisions.
            </p>
            <div className="pt-2 inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-indigo-600/30 border border-indigo-400/30 text-sm font-bold text-white">
              <span>Created by Yash Marathe</span>
              <span className="text-indigo-300">|</span>
              <span>SY A</span>
            </div>
          </div>
        </div>

        {/* Core Architecture */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {[
            {
              icon: Sparkles,
              title: '1. AI Parsing Layer',
              desc: 'Uses the Gemini API when configured via environment variables, with a transparent rule-based NLP fallback (“Demo AI Mode – Rule-based language understanding”). Extracts structured JSON and asks for clarification on ambiguous requests.',
            },
            {
              icon: Cpu,
              title: '2. Deterministic Scheduling Engine',
              desc: 'Written in Java 21 + Spring Boot. Enforces exact priorities: preserve time, preserve teacher, assign compatible faculty, shift periods only when required, and never invent unlisted resource availability.',
            },
            {
              icon: ShieldCheck,
              title: '3. Three-Level Clash Validation',
              desc: 'Independently checks Teacher Clash, Class Clash, Room Clash, Laboratory Compatibility, and Resource Availability before any atomic timetable commit.',
            },
            {
              icon: Layers,
              title: '4. Sequential State & Notices',
              desc: 'Maintains the live timetable as the single source of truth across multiple disruptions, preserves undo snapshots, and generates copy-ready student notices strictly from committed changes.',
            },
          ].map(({ icon: Icon, title, desc }) => (
            <div key={title} className="card p-5 space-y-2">
              <div className="flex items-center gap-2.5 text-sm font-bold text-[#101828]">
                <div className="w-8 h-8 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center">
                  <Icon className="w-4 h-4" />
                </div>
                <span>{title}</span>
              </div>
              <p className="text-xs text-slate-600 leading-relaxed">{desc}</p>
            </div>
          ))}
        </div>

        {/* Tech Stack */}
        <div className="card p-6">
          <div className="flex items-center gap-2 text-sm font-bold text-[#101828] mb-4">
            <Code2 className="w-4 h-4 text-indigo-600" />
            <span>Technology Stack</span>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
            {[
              { group: 'Frontend', items: 'React 18, Vite, Tailwind CSS, Framer Motion, Recharts, Lucide' },
              { group: 'Backend', items: 'Java 21, Spring Boot 3.3.6, Spring Web, Validation, Maven' },
              { group: 'AI Layer', items: 'Gemini API (env var) + Transparent Rule-based NLP Fallback' },
              { group: 'Deployment', items: 'Vercel (Frontend), Render + Docker (Backend)' },
            ].map((s) => (
              <div key={s.group} className="p-3.5 rounded-xl bg-slate-50 border border-slate-100">
                <div className="font-bold text-[#101828] mb-1">{s.group}</div>
                <div className="text-slate-600 leading-relaxed">{s.items}</div>
              </div>
            ))}
          </div>
        </div>

        {/* Live backend metadata & persistence transparency */}
        <div className="card p-5 space-y-3 text-xs text-slate-600">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-2">
              <Server className="w-4 h-4 text-slate-400" />
              <span>
                Backend Status: <strong className="text-emerald-700">{health?.status || 'Connecting...'}</strong>
                {' • '}
                Storage: <strong>{health?.persistenceMode || 'in-memory'}</strong>
              </span>
            </div>
            <span className="font-semibold text-[#101828]">Created by Yash Marathe | SY A</span>
          </div>
          <p className="text-[11px] text-slate-500 bg-slate-50 border border-slate-200/70 rounded-xl px-3.5 py-2.5 leading-relaxed">
            <strong>Demo Persistence Note:</strong> This deployment uses an atomic in-memory repository
            seeded with the official AIgnite 2026 baseline timetable so judges can test immediately
            with zero database latency. Changes reset if the backend server restarts or redeploys.
          </p>
        </div>
      </div>
    </AppLayout>
  );
}
