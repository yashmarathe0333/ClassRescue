import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import {
  ShieldCheck,
  Sparkles,
  ArrowRight,
  CalendarClock,
  CheckCircle2,
  Cpu,
  Megaphone,
  Layers,
  FlaskConical,
  Zap,
  ChevronRight,
} from 'lucide-react';
import { Footer } from '../components/layout/Footer';

export default function LandingPage() {
  return (
    <div className="min-h-screen bg-[#F8FAFC] flex flex-col">
      {/* Navbar */}
      <header className="sticky top-0 z-30 bg-white/85 backdrop-blur-md border-b border-slate-200/70">
        <div className="max-w-7xl mx-auto px-4 sm:px-8 h-16 flex items-center justify-between">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-[#101828] to-indigo-600 flex items-center justify-center text-white shadow-sm">
              <ShieldCheck className="w-5 h-5" />
            </div>
            <div>
              <span className="text-base font-extrabold tracking-tight text-[#101828]">
                ClassRescue
              </span>
              <span className="hidden sm:inline-block ml-2 px-2 py-0.5 text-[10px] font-bold uppercase tracking-wider rounded-full bg-indigo-50 text-indigo-600 border border-indigo-100">
                AIgnite 2026
              </span>
            </div>
          </Link>

          <nav className="hidden md:flex items-center gap-7 text-sm font-medium text-slate-600">
            <a href="#features" className="hover:text-[#101828] transition-colors">Features</a>
            <a href="#how-it-works" className="hover:text-[#101828] transition-colors">How it works</a>
            <Link to="/about" className="hover:text-[#101828] transition-colors">About</Link>
          </nav>

          <div className="flex items-center gap-2.5">
            <Link to="/assistant" className="hidden sm:inline-flex btn-secondary !py-2 !px-3.5 !text-xs">
              AI Assistant
            </Link>
            <Link to="/dashboard" className="btn-navy !py-2 !px-4 !text-xs">
              Open Dashboard
              <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
        </div>
      </header>

      {/* Hero Section */}
      <section className="relative overflow-hidden">
        <div className="absolute inset-0 bg-[radial-gradient(ellipse_at_top_right,_rgba(79,70,229,0.09),_transparent_55%),radial-gradient(ellipse_at_bottom_left,_rgba(59,130,246,0.07),_transparent_50%)] pointer-events-none" />
        <div className="max-w-7xl mx-auto px-4 sm:px-8 pt-14 pb-20 lg:pt-20 lg:pb-24 relative">
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-12 items-center">
            <motion.div
              initial={{ opacity: 0, y: 18 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.45 }}
              className="lg:col-span-6 space-y-6"
            >
              <div className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-white border border-slate-200 shadow-sm text-xs font-semibold text-slate-700">
                <Sparkles className="w-3.5 h-3.5 text-indigo-600" />
                <span>Unexpected disruption? Rescue your timetable in seconds.</span>
              </div>

              <h1 className="text-4xl sm:text-5xl lg:text-[3.4rem] font-extrabold tracking-tight text-[#101828] leading-[1.08]">
                Your timetable.{' '}
                <span className="text-transparent bg-clip-text bg-gradient-to-r from-indigo-600 to-blue-500">
                  Rescued by AI.
                </span>
              </h1>

              <p className="text-base sm:text-lg text-slate-600 leading-relaxed max-w-xl">
                Unexpected faculty leave or classroom disruption? ClassRescue intelligently
                reorganises your college timetable without creating new scheduling conflicts.
              </p>

              <div className="flex flex-wrap items-center gap-3 pt-2">
                <Link to="/dashboard" className="btn-primary !px-6 !py-3.5 !text-sm shadow-soft">
                  Launch ClassRescue
                  <ArrowRight className="w-4 h-4" />
                </Link>
                <a href="#features" className="btn-secondary !px-6 !py-3.5 !text-sm">
                  Explore Features
                </a>
              </div>

              <div className="flex flex-wrap items-center gap-x-6 gap-y-2 pt-3 text-xs font-medium text-slate-500">
                <span className="inline-flex items-center gap-1.5">
                  <CheckCircle2 className="w-4 h-4 text-emerald-500" />
                  3-Level Clash Protection
                </span>
                <span className="inline-flex items-center gap-1.5">
                  <CheckCircle2 className="w-4 h-4 text-emerald-500" />
                  Explainable Decisions
                </span>
                <span className="inline-flex items-center gap-1.5">
                  <CheckCircle2 className="w-4 h-4 text-emerald-500" />
                  Instant Student Notices
                </span>
              </div>
            </motion.div>

            {/* Timetable-inspired Live Recovery Visual */}
            <motion.div
              initial={{ opacity: 0, y: 24 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.55, delay: 0.1 }}
              className="lg:col-span-6"
            >
              <div className="bg-white rounded-3xl border border-slate-200/90 shadow-elevated p-5 sm:p-6 space-y-4">
                <div className="flex items-center justify-between pb-3 border-b border-slate-100">
                  <div className="flex items-center gap-2">
                    <span className="w-2.5 h-2.5 rounded-full bg-red-400" />
                    <span className="w-2.5 h-2.5 rounded-full bg-amber-400" />
                    <span className="w-2.5 h-2.5 rounded-full bg-emerald-400" />
                    <span className="ml-2 text-xs font-semibold text-slate-500">
                      Live Recovery Preview
                    </span>
                  </div>
                  <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[10px] font-bold bg-emerald-50 text-emerald-700 border border-emerald-200">
                    <CheckCircle2 className="w-3 h-3" />
                    0 Clashes
                  </span>
                </div>

                {/* Natural language input preview */}
                <div className="rounded-2xl bg-[#101828] text-white p-4 text-xs sm:text-sm flex items-center justify-between gap-3">
                  <div className="flex items-center gap-2.5 min-w-0">
                    <Sparkles className="w-4 h-4 text-blue-400 shrink-0" />
                    <span className="font-medium truncate">
                      &ldquo;Patil sir is on leave after 11.&rdquo;
                    </span>
                  </div>
                  <span className="px-2.5 py-1 rounded-lg bg-indigo-600 text-[10px] font-bold uppercase shrink-0">
                    Parsed
                  </span>
                </div>

                {/* Mini timetable cards */}
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
                  <div className="rounded-xl border border-slate-200 bg-slate-50/70 p-3.5">
                    <div className="flex items-center justify-between text-[11px] font-mono text-slate-400">
                      <span>10–11 AM</span>
                      <span>SY-A</span>
                    </div>
                    <div className="font-bold text-[#101828] mt-1">DSA Lecture</div>
                    <div className="text-slate-600 mt-0.5">Patil • Room 301</div>
                  </div>
                  <div className="rounded-xl border border-slate-200 bg-slate-50/70 p-3.5">
                    <div className="flex items-center justify-between text-[11px] font-mono text-slate-400">
                      <span>11–12 PM</span>
                      <span>SY-A</span>
                    </div>
                    <div className="font-bold text-[#101828] mt-1">DBMS Lab</div>
                    <div className="text-slate-600 mt-0.5">Kulkarni • Lab 2</div>
                  </div>
                  <div className="rounded-xl border-2 border-emerald-400 bg-emerald-50/70 p-3.5 ring-4 ring-emerald-500/10 sm:col-span-2">
                    <div className="flex items-center justify-between">
                      <span className="text-[11px] font-mono font-bold text-emerald-800">
                        11–12 PM • SY-B • RESCUED
                      </span>
                      <span className="px-2 py-0.5 rounded-full bg-emerald-600 text-white text-[10px] font-bold">
                        Updated
                      </span>
                    </div>
                    <div className="mt-1.5 flex flex-wrap items-center gap-2 text-sm font-bold text-[#101828]">
                      <span>DSA</span>
                      <span className="text-slate-400 font-normal line-through text-xs">Patil / 302</span>
                      <ChevronRight className="w-3.5 h-3.5 text-emerald-600" />
                      <span className="text-emerald-800">Deshmukh / Room 303</span>
                    </div>
                    <p className="text-[11px] text-emerald-800/80 mt-1.5 leading-snug">
                      Deshmukh is free 11–1 PM. Room 303 is free 10–1 PM. Zero conflicts detected.
                    </p>
                  </div>
                </div>
              </div>
            </motion.div>
          </div>
        </div>
      </section>

      {/* Feature Highlights */}
      <section id="features" className="py-20 bg-white border-y border-slate-200/80">
        <div className="max-w-7xl mx-auto px-4 sm:px-8">
          <div className="max-w-2xl mb-12">
            <div className="text-xs font-bold uppercase tracking-wider text-indigo-600">
              Built like an Intelligent Coordinator
            </div>
            <h2 className="text-3xl font-extrabold text-[#101828] mt-2 tracking-tight">
              AI interprets. Java validates. Zero conflicts ever.
            </h2>
            <p className="text-slate-600 mt-3 text-sm sm:text-base leading-relaxed">
              ClassRescue combines natural-language disruption understanding with a deterministic
              backend scheduling engine that refuses to commit an invalid timetable.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
            {[
              {
                icon: Sparkles,
                title: 'Natural Language Disruption Input',
                desc: 'Type everyday messages like “Patil sir won’t be available post 11” or “Lab 2 PCs are down today” — with clear clarification if anything is ambiguous.',
                color: 'bg-indigo-50 text-indigo-600',
              },
              {
                icon: Cpu,
                title: 'Deterministic Scheduling Engine',
                desc: 'Preserves original lecture times and faculty first, checks real listed free periods only, and never invents teachers, rooms, or availability.',
                color: 'bg-blue-50 text-blue-600',
              },
              {
                icon: ShieldCheck,
                title: '3-Level Clash Protection',
                desc: 'Independent atomic validation verifies Teacher, Class, and Room overlaps before committing any update to the live timetable.',
                color: 'bg-emerald-50 text-emerald-600',
              },
              {
                icon: FlaskConical,
                title: 'Laboratory Rule Enforcement',
                desc: 'Practical sessions are strictly assigned to compatible laboratories. Ordinary classrooms like Room 303 can never replace a lab.',
                color: 'bg-purple-50 text-purple-600',
              },
              {
                icon: Layers,
                title: 'Sequential Multi-Disruption Recovery',
                desc: 'Each new disruption builds on the latest committed timetable — preserving previous rescues while keeping history and undo ready.',
                color: 'bg-amber-50 text-amber-600',
              },
              {
                icon: Megaphone,
                title: 'Instant Student Notices',
                desc: 'Generates concise, copy-ready announcements exclusively from confirmed schedule changes for every affected class group.',
                color: 'bg-slate-100 text-[#101828]',
              },
            ].map(({ icon: Icon, title, desc, color }) => (
              <div key={title} className="card-hover p-6">
                <div className={`w-11 h-11 rounded-xl flex items-center justify-center mb-4 ${color}`}>
                  <Icon className="w-5 h-5" />
                </div>
                <h3 className="text-base font-bold text-[#101828]">{title}</h3>
                <p className="text-sm text-slate-600 mt-2 leading-relaxed">{desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* How It Works */}
      <section id="how-it-works" className="py-20 bg-[#F8FAFC]">
        <div className="max-w-7xl mx-auto px-4 sm:px-8">
          <div className="text-center max-w-2xl mx-auto mb-12">
            <div className="text-xs font-bold uppercase tracking-wider text-indigo-600">
              Three-Step Recovery Flow
            </div>
            <h2 className="text-3xl font-extrabold text-[#101828] mt-2 tracking-tight">
              From disruption message to notified students
            </h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {[
              {
                step: '01',
                icon: Zap,
                title: 'Describe the Disruption',
                desc: 'Enter the faculty leave, room outage, or lab failure in plain English. AI extracts structured JSON intent and verifies resources against the dataset.',
              },
              {
                step: '02',
                icon: CalendarClock,
                title: 'Validate & Reorganise',
                desc: 'The Java Scheduling Engine identifies affected classes, finds clash-free replacements, enforces lab rules, and commits atomically only when valid.',
              },
              {
                step: '03',
                icon: Megaphone,
                title: 'Notify Students Instantly',
                desc: 'Inspect explainable replacement reasons, view the updated live timetable diff, and copy ready-to-send notices for affected classes.',
              },
            ].map(({ step, icon: Icon, title, desc }) => (
              <div key={step} className="card p-7 relative">
                <div className="flex items-center justify-between mb-4">
                  <div className="w-10 h-10 rounded-xl bg-[#101828] text-white flex items-center justify-center">
                    <Icon className="w-5 h-5" />
                  </div>
                  <span className="font-mono text-2xl font-extrabold text-slate-200">{step}</span>
                </div>
                <h3 className="text-base font-bold text-[#101828]">{title}</h3>
                <p className="text-sm text-slate-600 mt-2 leading-relaxed">{desc}</p>
              </div>
            ))}
          </div>

          <div className="mt-12 rounded-3xl bg-[#101828] text-white p-8 sm:p-10 flex flex-col md:flex-row items-center justify-between gap-6 shadow-elevated">
            <div>
              <h3 className="text-2xl font-extrabold tracking-tight">
                Ready to see ClassRescue in action?
              </h3>
              <p className="text-slate-300 text-sm mt-2 max-w-xl">
                Try Official Scenario 1 (&ldquo;Patil sir is on leave after 11.&rdquo;) followed
                by Scenario 2 (&ldquo;Lab 2 PCs are down today.&rdquo;) in seconds.
              </p>
            </div>
            <Link to="/assistant" className="btn-primary !bg-indigo-500 hover:!bg-indigo-400 !px-6 !py-3.5 shrink-0">
              Try AI Assistant
              <ArrowRight className="w-4 h-4" />
            </Link>
          </div>
        </div>
      </section>

      <Footer />
    </div>
  );
}
