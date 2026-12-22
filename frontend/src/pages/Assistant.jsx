import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Sparkles, Send, Loader2, Eye, Zap } from 'lucide-react';
import { AppLayout } from '../components/layout/AppLayout';
import { ParsedIntentCard } from '../components/assistant/ParsedIntentCard';
import { ResolutionPanel } from '../components/assistant/ResolutionPanel';
import { api } from '../services/api';
import { useToast } from '../components/common/Toast';

const QUICK_SCENARIOS = [
  {
    label: 'Scenario 1: Patil leave after 11',
    text: 'Patil sir is on leave after 11.',
    tag: 'Official',
  },
  {
    label: 'Scenario 2: Lab 2 PCs down',
    text: 'Lab 2 PCs are down today.',
    tag: 'Official',
  },
  {
    label: 'Natural phrasing: post 11',
    text: "Patil sir won't be available post 11.",
    tag: 'NLP',
  },
  {
    label: 'Subject ref: DBMS lab',
    text: 'DBMS lab is unavailable today.',
    tag: 'NLP',
  },
  {
    label: 'Room outage: Room 301',
    text: 'Room 301 is unavailable from 10.',
    tag: 'Room',
  },
  {
    label: 'No impact: Kulkarni 12–1',
    text: 'Kulkarni sir is absent between 12 and 1.',
    tag: 'Edge Case',
  },
  {
    label: 'Ambiguous: missing time',
    text: 'Patil sir is unavailable',
    tag: 'Clarify',
  },
];

export default function Assistant({
  timetable,
  health,
  backendError,
  onRefresh,
  onUndo,
  onReset,
  busy,
}) {
  const [searchParams] = useSearchParams();
  const [message, setMessage] = useState(searchParams.get('q') || '');
  const [processing, setProcessing] = useState(false);
  const [lastResult, setLastResult] = useState(null);
  const [isPreview, setIsPreview] = useState(false);
  const [feed, setFeed] = useState([]);
  const { showToast } = useToast();

  useEffect(() => {
    const q = searchParams.get('q');
    if (q) {
      setMessage(q);
    }
  }, [searchParams]);

  const runAction = async (mode, overrideText) => {
    const text = (overrideText ?? message).trim();
    if (!text) {
      showToast('Please enter a disruption message first.', 'error');
      return;
    }
    setProcessing(true);
    try {
      const result =
        mode === 'analyze'
          ? await api.analyzeDisruption(text)
          : await api.resolveDisruption(text);

      setIsPreview(mode === 'analyze');
      setLastResult(result);
      setFeed((prev) => [{ id: `${Date.now()}`, query: text, mode, result }, ...prev]);

      if (mode === 'resolve') {
        if (result.applied) {
          showToast('Timetable updated atomically with 0 clashes!', 'success');
          await onRefresh();
        } else if (result.status === 'NEEDS_CLARIFICATION') {
          showToast('Clarification needed before scheduling.', 'info');
        } else if (result.status === 'NO_IMPACT') {
          showToast('No scheduled lectures are affected.', 'info');
        } else {
          showToast('Could not resolve safely — timetable unchanged.', 'error');
        }
      }
      if (mode === 'resolve' && !overrideText) {
        setMessage('');
      }
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setProcessing(false);
    }
  };

  return (
    <AppLayout
      title="AI Disruption Assistant"
      subtitle="Describe unexpected disruptions in everyday language to trigger clash-free recovery"
      health={health}
      backendError={backendError}
      canUndo={timetable?.canUndo}
      onUndo={onUndo}
      onReset={onReset}
      busy={busy || processing}
    >
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Left: Input + Results */}
        <div className="lg:col-span-8 space-y-5">
          {/* Input composer */}
          <div className="card p-5 sm:p-6 space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <div className="w-8 h-8 rounded-xl bg-indigo-600 text-white flex items-center justify-center">
                  <Sparkles className="w-4 h-4" />
                </div>
                <div>
                  <h2 className="text-sm font-bold text-[#101828]">Coordinator Input</h2>
                  <p className="text-xs text-slate-500">
                    Processes against the latest live timetable state
                  </p>
                </div>
              </div>
              <span
                className={`text-[11px] font-semibold px-2.5 py-1 rounded-full border ${
                  health?.aiLive
                    ? 'bg-blue-50 text-blue-700 border-blue-200'
                    : 'bg-amber-50 text-amber-700 border-amber-200'
                }`}
              >
                {health?.aiModeLabel || 'Demo AI Mode – Rule-based language understanding'}
              </span>
            </div>

            <textarea
              rows={3}
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) {
                  runAction('resolve');
                }
              }}
              placeholder='Type a disruption, e.g. "Patil sir is on leave after 11." or "Lab 2 PCs are down today."'
              className="input-field resize-none !text-sm !py-3"
              disabled={processing}
            />

            <div className="flex flex-wrap items-center justify-between gap-3">
              <span className="text-[11px] text-slate-400">
                Tip: Press <kbd className="px-1.5 py-0.5 rounded bg-slate-100 border text-slate-600">Ctrl</kbd> + <kbd className="px-1.5 py-0.5 rounded bg-slate-100 border text-slate-600">Enter</kbd> to Rescue immediately
              </span>
              <div className="flex items-center gap-2">
                <button
                  onClick={() => runAction('analyze')}
                  disabled={processing || !message.trim()}
                  className="btn-secondary !py-2 !px-3.5 !text-xs"
                >
                  {processing ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Eye className="w-3.5 h-3.5" />}
                  Preview Only
                </button>
                <button
                  onClick={() => runAction('resolve')}
                  disabled={processing || !message.trim()}
                  className="btn-primary !py-2 !px-4 !text-xs"
                >
                  {processing ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Send className="w-3.5 h-3.5" />}
                  Analyze &amp; Rescue Timetable
                </button>
              </div>
            </div>
          </div>

          {/* Loading state */}
          {processing && (
            <div className="card p-8 flex flex-col items-center gap-3 text-center">
              <Loader2 className="w-7 h-7 animate-spin text-indigo-600" />
              <div className="text-sm font-bold text-[#101828]">Analyzing disruption &amp; validating conflicts...</div>
              <p className="text-xs text-slate-500">
                Checking Teacher, Class, Room clashes, lab compatibility, and explicit availability.
              </p>
            </div>
          )}

          {/* Latest Result */}
          {!processing && lastResult && (
            <div className="space-y-4">
              <ParsedIntentCard parsed={lastResult.parsedDisruption} />
              <ResolutionPanel result={lastResult} isPreview={isPreview} />
            </div>
          )}

          {/* Session Prompt Welcome */}
          {!processing && !lastResult && (
            <div className="card p-8 text-center space-y-3">
              <div className="w-12 h-12 rounded-2xl bg-indigo-50 text-indigo-600 flex items-center justify-center mx-auto border border-indigo-100">
                <Zap className="w-6 h-6" />
              </div>
              <h3 className="text-base font-bold text-[#101828]">Ready for the Official Demo</h3>
              <p className="text-sm text-slate-500 max-w-md mx-auto">
                Click <strong>Scenario 1</strong> on the right to simulate Patil sir&apos;s leave,
                then click <strong>Scenario 2</strong> to simulate Lab 2 PCs going down on the
                updated timetable.
              </p>
            </div>
          )}

          {/* Previous assistant turns in this session */}
          {feed.length > 1 && (
            <div className="space-y-2 pt-2">
              <div className="text-xs font-bold uppercase tracking-wider text-slate-400">
                Earlier Checks This Session
              </div>
              {feed.slice(1).map((item) => (
                <button
                  key={item.id}
                  onClick={() => {
                    setLastResult(item.result);
                    setIsPreview(item.mode === 'analyze');
                  }}
                  className="w-full text-left card-hover px-4 py-3 flex items-center justify-between gap-3 text-xs"
                >
                  <span className="font-semibold text-[#101828] truncate">&ldquo;{item.query}&rdquo;</span>
                  <span className="text-slate-500 shrink-0">{item.result.status}</span>
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Right: Quick Demo Scenarios */}
        <div className="lg:col-span-4 space-y-5">
          <div className="card p-5 space-y-3">
            <div>
              <h3 className="text-sm font-bold text-[#101828]">Quick Test Scenarios</h3>
              <p className="text-xs text-slate-500 mt-0.5">
                Click any scenario to populate, or run it directly
              </p>
            </div>
            <div className="space-y-2">
              {QUICK_SCENARIOS.map((sc) => (
                <button
                  key={sc.label}
                  onClick={() => {
                    setMessage(sc.text);
                    runAction('resolve', sc.text);
                  }}
                  disabled={processing}
                  className="w-full text-left rounded-xl border border-slate-200/80 hover:border-indigo-300 hover:bg-indigo-50/40 p-3 transition-all group"
                >
                  <div className="flex items-center justify-between gap-2 mb-1">
                    <span className="text-xs font-bold text-[#101828] group-hover:text-indigo-700">
                      {sc.label}
                    </span>
                    <span
                      className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${
                        sc.tag === 'Official'
                          ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                          : 'bg-slate-100 text-slate-600'
                      }`}
                    >
                      {sc.tag}
                    </span>
                  </div>
                  <div className="text-[11px] text-slate-500">&ldquo;{sc.text}&rdquo;</div>
                </button>
              ))}
            </div>
          </div>

          <div className="card p-5 space-y-2.5 text-xs text-slate-600">
            <h3 className="text-sm font-bold text-[#101828]">Scheduling Guarantees</h3>
            <ul className="space-y-2 leading-relaxed">
              <li>• AI only parses intent; Java decides every schedule change.</li>
              <li>• Unlisted free periods are <strong>never</strong> invented or assumed.</li>
              <li>• Laboratory sessions can <strong>never</strong> use ordinary classrooms.</li>
              <li>• Atomic updates commit only when Teacher, Class, and Room clashes are all zero.</li>
            </ul>
          </div>
        </div>
      </div>
    </AppLayout>
  );
}
