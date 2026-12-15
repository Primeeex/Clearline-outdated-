import { useEffect, useMemo, useRef, useState } from 'react';
import { Plus, Trash2, X } from 'lucide-react';
import { DEFAULT_TRIGGERS } from '../lib/cbtData';
import {
  computeHourlyRiskHeatmap,
  computePeakRiskHour,
  computeResistanceRate,
  computeTopTriggers,
  triggerCounterStrategy,
} from '../lib/quitStats';
import { CravingOutcome, CravingRecord, QuitAttemptRecord } from '../lib/types';

interface JournalViewProps {
  cravings: CravingRecord[];
  quitAttempts: QuitAttemptRecord[];
  customTriggers: string[];
  currencySymbol: string;
  onLogCraving: (entry: Omit<CravingRecord, 'id' | 'timestampMillis'>) => void;
  onDeleteCraving: (id: string) => void;
  onLogSingleSlip: (units: number, trigger: string, reflection: string) => void;
  onFullReset: (trigger: string, reflection: string) => void;
  onAddCustomTrigger: (label: string) => void;
}

const COPING_TOOLS = [
  'Urge Surfing',
  '4-7-8 Breathing',
  'Cold Water',
  '5-Min Walk',
  'Mini-Game',
  'Texted Buddy',
];

export function JournalView({
  cravings,
  quitAttempts,
  customTriggers,
  currencySymbol,
  onLogCraving,
  onDeleteCraving,
  onLogSingleSlip,
  onFullReset,
  onAddCustomTrigger,
}: JournalViewProps) {
  const [rangeDays, setRangeDays] = useState<7 | 30 | 0>(7);
  const [showLogModal, setShowLogModal] = useState(false);
  const [showSlipModal, setShowSlipModal] = useState(false);

  const filtered = useMemo(() => {
    if (rangeDays === 0) return cravings;
    const cutoff = Date.now() - rangeDays * 86_400_000;
    return cravings.filter((c) => c.timestampMillis >= cutoff);
  }, [cravings, rangeDays]);

  const resistancePct = Math.round(computeResistanceRate(filtered) * 100);
  const avgMood = filtered.length === 0 ? 0 : filtered.reduce((acc, c) => acc + c.mood, 0) / filtered.length;
  const hourlyBuckets = useMemo(() => computeHourlyRiskHeatmap(cravings), [cravings]);
  const peakHour = useMemo(() => computePeakRiskHour(cravings), [cravings]);
  const topTriggers = useMemo(() => computeTopTriggers(cravings), [cravings]);

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-slate-900 dark:text-slate-100">
            Craving & Trigger Journal
          </h1>
          <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
            Spot patterns early and respond with evidence-based counter-strategies.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <button
            type="button"
            onClick={() => setShowLogModal(true)}
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-teal-700 px-4 py-2 text-sm font-semibold text-white transition-colors hover:bg-teal-800 whitespace-nowrap"
          >
            <Plus className="h-4 w-4" />
            Log Craving
          </button>
          <button
            type="button"
            onClick={() => setShowSlipModal(true)}
            className="min-h-[44px] rounded-xl border border-slate-200 px-4 py-2 text-sm font-semibold text-slate-800 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800 whitespace-nowrap"
          >
            Compassionate Slip Check-In
          </button>
        </div>
      </div>

      {/* Range Filter */}
      <div className="inline-flex rounded-xl bg-slate-100 p-1 dark:bg-slate-800" role="tablist" aria-label="Time range">
        {(
          [
            { days: 7 as const, label: '7 Days' },
            { days: 30 as const, label: '30 Days' },
            { days: 0 as const, label: 'All Time' },
          ] as const
        ).map((tab) => (
          <button
            key={tab.days}
            type="button"
            role="tab"
            aria-selected={rangeDays === tab.days}
            onClick={() => setRangeDays(tab.days)}
            className={`min-h-[38px] rounded-lg px-4 text-xs font-semibold transition-colors whitespace-nowrap ${
              rangeDays === tab.days
                ? 'bg-white text-slate-900 shadow-sm dark:bg-slate-900 dark:text-slate-100'
                : 'text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-100'
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {/* Analytics Row: Canvas Intensity Chart + 24-Hour Heatmap */}
      <div className="grid gap-6 lg:grid-cols-2">
        <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <div className="flex flex-wrap items-baseline justify-between gap-2">
            <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
              Craving Intensity & Resistance
            </h2>
            <p className="font-mono-tabular text-xs text-slate-500 dark:text-slate-400">
              {filtered.length} logged · {resistancePct}% resisted · Avg mood {avgMood.toFixed(1)}/5
            </p>
          </div>
          <CravingBarCanvas entries={filtered} />
        </section>

        <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <div className="flex flex-wrap items-baseline justify-between gap-2">
            <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
              24-Hour Craving Risk Heatmap
            </h2>
            <p className="font-mono-tabular text-xs text-slate-500 dark:text-slate-400">
              {peakHour !== null
                ? `Peak window: ${String(peakHour).padStart(2, '0')}:00–${String(peakHour).padStart(2, '0')}:59`
                : 'Log cravings to map peak hours'}
            </p>
          </div>
          <HourlyHeatmapCanvas buckets={hourlyBuckets} />
          <p className="mt-2 text-xs text-slate-500 dark:text-slate-400">
            Top row: 00:00–11:00 · Bottom row: 12:00–23:00 (darker coral indicates higher risk)
          </p>
        </section>
      </div>

      {/* Top Triggers */}
      {topTriggers.length > 0 && (
        <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
            Top Triggers & Counter-Strategies
          </h2>
          <div className="mt-4 grid gap-4 md:grid-cols-2">
            {topTriggers.slice(0, 6).map(({ trigger, count }) => {
              const pct = Math.round((count / topTriggers[0].count) * 100);
              return (
                <div key={trigger} className="space-y-1.5 border-b border-slate-100 pb-3 dark:border-slate-800">
                  <div className="flex items-center justify-between text-sm">
                    <span className="font-semibold text-slate-900 dark:text-slate-100">{trigger}</span>
                    <span className="font-mono-tabular text-xs text-slate-500 dark:text-slate-400">
                      {count} {count === 1 ? 'craving' : 'cravings'}
                    </span>
                  </div>
                  <div className="h-1.5 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
                    <div className="h-full rounded-full bg-teal-700 dark:bg-teal-400" style={{ width: `${pct}%` }} />
                  </div>
                  <p className="text-xs leading-relaxed text-slate-600 dark:text-slate-400">
                    {triggerCounterStrategy(trigger)}
                  </p>
                </div>
              );
            })}
          </div>
        </section>
      )}

      {/* Entries List */}
      <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
        <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">Logged Cravings</h2>
        {filtered.length === 0 ? (
          <p className="mt-3 text-sm text-slate-500 dark:text-slate-400">
            No cravings logged in this window yet. Use &ldquo;Log Craving&rdquo; whenever an urge passes to build your
            trigger intelligence.
          </p>
        ) : (
          <ul className="mt-4 divide-y divide-slate-100 dark:divide-slate-800">
            {filtered.map((entry) => (
              <li key={entry.id} className="flex items-start justify-between gap-4 py-4">
                <div className="min-w-0 flex-1">
                  <div className="flex flex-wrap items-center gap-2 text-xs font-semibold">
                    <span
                      className={
                        entry.outcome === 'RESISTED'
                          ? 'text-emerald-700 dark:text-emerald-400'
                          : 'text-rose-600 dark:text-rose-400'
                      }
                    >
                      {entry.outcome === 'RESISTED' ? 'Resisted' : 'Slipped'}
                    </span>
                    <span aria-hidden="true" className="text-slate-400">
                      ·
                    </span>
                    <span className="font-mono-tabular text-slate-600 dark:text-slate-300">
                      Intensity {entry.intensity}/10
                    </span>
                    <span aria-hidden="true" className="text-slate-400">
                      ·
                    </span>
                    <span className="text-slate-500 dark:text-slate-400">
                      {new Date(entry.timestampMillis).toLocaleString(undefined, {
                        month: 'short',
                        day: 'numeric',
                        hour: '2-digit',
                        minute: '2-digit',
                      })}
                    </span>
                  </div>
                  <p className="mt-1 text-sm font-semibold text-slate-900 dark:text-slate-100">
                    {entry.triggers.join(' · ')} — Tool: {entry.copingTool}
                  </p>
                  {entry.note && (
                    <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">{entry.note}</p>
                  )}
                </div>

                <button
                  type="button"
                  onClick={() => onDeleteCraving(entry.id)}
                  aria-label={`Delete craving from ${new Date(entry.timestampMillis).toLocaleDateString()}`}
                  className="flex min-h-[44px] min-w-[44px] shrink-0 items-center justify-center rounded-xl text-slate-400 hover:bg-slate-100 hover:text-rose-600 dark:hover:bg-slate-800"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </li>
            ))}
          </ul>
        )}
      </section>

      {/* Archived Quit History */}
      {quitAttempts.length > 0 && (
        <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
            Quit History Log (Archived Attempts)
          </h2>
          <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
            Past progress is preserved whenever you choose a compassionate full reset.
          </p>
          <ul className="mt-4 divide-y divide-slate-100 dark:divide-slate-800">
            {quitAttempts.map((att) => (
              <li key={att.id} className="py-3.5">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="font-mono-tabular text-sm font-semibold text-slate-900 dark:text-slate-100">
                    {Math.floor(att.durationSeconds / 86400)}d {Math.floor((att.durationSeconds % 86400) / 3600)}h
                    smoke-free
                  </span>
                  <span className="font-mono-tabular text-xs text-slate-500 dark:text-slate-400">
                    {currencySymbol}
                    {att.moneySaved.toFixed(2)} saved · {Math.floor(att.unitsAvoided)} avoided
                  </span>
                </div>
                {att.note && <p className="mt-1 text-xs text-slate-600 dark:text-slate-400">{att.note}</p>}
              </li>
            ))}
          </ul>
        </section>
      )}

      {/* Log Craving Modal */}
      {showLogModal && (
        <LogCravingModal
          customTriggers={customTriggers}
          onAddCustomTrigger={onAddCustomTrigger}
          onClose={() => setShowLogModal(false)}
          onSubmit={(entry) => {
            onLogCraving(entry);
            setShowLogModal(false);
          }}
        />
      )}

      {/* Compassionate Slip Modal */}
      {showSlipModal && (
        <SlipModal
          onClose={() => setShowSlipModal(false)}
          onSingleSlip={(units, trigger, reflection) => {
            onLogSingleSlip(units, trigger, reflection);
            setShowSlipModal(false);
          }}
          onFullReset={(trigger, reflection) => {
            onFullReset(trigger, reflection);
            setShowSlipModal(false);
          }}
        />
      )}
    </div>
  );
}

function CravingBarCanvas({ entries }: { entries: CravingRecord[] }) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const w = canvas.width;
    const h = canvas.height;
    ctx.clearRect(0, 0, w, h);

    const slice = entries.slice(0, 14).reverse();
    if (slice.length === 0) {
      ctx.fillStyle = '#94A3B8';
      ctx.font = '500 13px "Plus Jakarta Sans", sans-serif';
      ctx.fillText('No data in this timeframe yet.', 12, h / 2);
      return;
    }

    const slot = w / slice.length;
    const barW = Math.min(34, slot * 0.62);
    slice.forEach((rec, i) => {
      const barH = Math.max(12, (rec.intensity / 10) * (h - 24));
      const x = i * slot + (slot - barW) / 2;
      const y = h - barH - 4;
      ctx.fillStyle = rec.outcome === 'RESISTED' ? '#0F766E' : '#E11D48';
      ctx.beginPath();
      ctx.roundRect(x, y, barW, barH, 6);
      ctx.fill();
    });
  }, [entries]);

  return (
    <canvas
      ref={canvasRef}
      width={560}
      height={148}
      data-testid="craving-chart-canvas"
      className="mt-4 h-36 w-full block"
    />
  );
}

function HourlyHeatmapCanvas({ buckets }: { buckets: number[] }) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const w = canvas.width;
    const h = canvas.height;
    ctx.clearRect(0, 0, w, h);

    const peak = Math.max(1, ...buckets);
    const cols = 12;
    const rows = 2;
    const cellW = w / cols;
    const cellH = h / rows;

    for (let hour = 0; hour < 24; hour++) {
      const r = Math.floor(hour / 12);
      const c = hour % 12;
      const count = buckets[hour];
      const alpha = count === 0 ? 0.1 : 0.28 + 0.72 * (count / peak);
      ctx.fillStyle = count === 0 ? 'rgba(15, 118, 110, 0.12)' : `rgba(225, 29, 72, ${alpha})`;
      ctx.beginPath();
      ctx.roundRect(c * cellW + 4, r * cellH + 4, cellW - 8, cellH - 8, 8);
      ctx.fill();

      ctx.fillStyle = count > 0 && count / peak > 0.5 ? '#FFFFFF' : '#64748B';
      ctx.font = '600 11px "JetBrains Mono", monospace';
      ctx.fillText(String(hour).padStart(2, '0'), c * cellW + 10, r * cellH + 22);
    }
  }, [buckets]);

  return (
    <canvas
      ref={canvasRef}
      width={560}
      height={110}
      data-testid="craving-heatmap-canvas"
      className="mt-4 h-28 w-full block"
    />
  );
}

function LogCravingModal({
  customTriggers,
  onAddCustomTrigger,
  onClose,
  onSubmit,
}: {
  customTriggers: string[];
  onAddCustomTrigger: (label: string) => void;
  onClose: () => void;
  onSubmit: (entry: Omit<CravingRecord, 'id' | 'timestampMillis'>) => void;
}) {
  const [intensity, setIntensity] = useState(6);
  const [mood, setMood] = useState(3);
  const [selectedTriggers, setSelectedTriggers] = useState<string[]>(['Stress']);
  const [newTrigger, setNewTrigger] = useState('');
  const [copingTool, setCopingTool] = useState(COPING_TOOLS[0]);
  const [outcome, setOutcome] = useState<CravingOutcome>('RESISTED');
  const [note, setNote] = useState('');

  const allTriggers = [...DEFAULT_TRIGGERS, ...customTriggers];

  const toggleTrigger = (t: string) => {
    setSelectedTriggers((prev) => (prev.includes(t) ? prev.filter((item) => item !== t) : [...prev, t]));
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 p-4 backdrop-blur-sm"
      role="dialog"
      aria-modal="true"
      aria-label="Log Craving"
    >
      <div className="amoled-surface max-h-[90vh] w-full max-w-lg overflow-y-auto rounded-2xl border border-slate-200 bg-white p-6 shadow-xl dark:border-slate-800 dark:bg-slate-900">
        <div className="flex items-center justify-between">
          <h3 className="text-lg font-semibold text-slate-900 dark:text-slate-100">Log a Craving</h3>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close craving dialog"
            className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="mt-4 space-y-4">
          <div>
            <label htmlFor="craving-intensity" className="flex justify-between text-sm font-medium">
              <span>Craving intensity</span>
              <span className="font-mono-tabular font-semibold text-teal-700 dark:text-teal-400">{intensity} / 10</span>
            </label>
            <input
              id="craving-intensity"
              type="range"
              min={1}
              max={10}
              value={intensity}
              onChange={(e) => setIntensity(Number(e.target.value))}
              className="mt-1.5 w-full accent-teal-700"
            />
          </div>

          <div>
            <label htmlFor="craving-mood" className="flex justify-between text-sm font-medium">
              <span>Current mood (1 = low, 5 = great)</span>
              <span className="font-mono-tabular font-semibold text-teal-700 dark:text-teal-400">{mood} / 5</span>
            </label>
            <input
              id="craving-mood"
              type="range"
              min={1}
              max={5}
              value={mood}
              onChange={(e) => setMood(Number(e.target.value))}
              className="mt-1.5 w-full accent-teal-700"
            />
          </div>

          <div>
            <span className="block text-sm font-medium">Triggers</span>
            <div className="mt-2 flex flex-wrap gap-2">
              {allTriggers.map((trig) => {
                const active = selectedTriggers.includes(trig);
                return (
                  <button
                    key={trig}
                    type="button"
                    onClick={() => toggleTrigger(trig)}
                    className={`min-h-[36px] rounded-lg border px-3 text-xs font-medium ${
                      active
                        ? 'border-teal-700 bg-teal-700 text-white'
                        : 'border-slate-200 text-slate-700 dark:border-slate-700 dark:text-slate-300'
                    }`}
                  >
                    {trig}
                  </button>
                );
              })}
            </div>
            <div className="mt-2.5 flex gap-2">
              <input
                type="text"
                value={newTrigger}
                onChange={(e) => setNewTrigger(e.target.value)}
                placeholder="Add custom trigger..."
                aria-label="Add custom trigger"
                className="flex-1 rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs dark:border-slate-700 dark:bg-slate-950"
              />
              <button
                type="button"
                onClick={() => {
                  const clean = newTrigger.trim();
                  if (clean) {
                    onAddCustomTrigger(clean);
                    setSelectedTriggers((p) => (p.includes(clean) ? p : [...p, clean]));
                    setNewTrigger('');
                  }
                }}
                className="min-h-[38px] rounded-xl border border-slate-200 px-3 text-xs font-semibold hover:bg-slate-50 dark:border-slate-700 dark:hover:bg-slate-800"
              >
                Add
              </button>
            </div>
          </div>

          <div className="grid gap-3 sm:grid-cols-2">
            <div>
              <label htmlFor="coping-tool" className="block text-sm font-medium">
                Coping tool used
              </label>
              <select
                id="coping-tool"
                value={copingTool}
                onChange={(e) => setCopingTool(e.target.value)}
                className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-sm dark:border-slate-700 dark:bg-slate-950"
              >
                {COPING_TOOLS.map((t) => (
                  <option key={t} value={t}>
                    {t}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <span className="block text-sm font-medium">Outcome</span>
              <div className="mt-1.5 grid grid-cols-2 gap-2">
                {(['RESISTED', 'SLIPPED'] as CravingOutcome[]).map((o) => (
                  <button
                    key={o}
                    type="button"
                    onClick={() => setOutcome(o)}
                    className={`min-h-[42px] rounded-xl border text-xs font-semibold ${
                      outcome === o
                        ? o === 'RESISTED'
                          ? 'border-emerald-700 bg-emerald-700 text-white'
                          : 'border-rose-600 bg-rose-600 text-white'
                        : 'border-slate-200 text-slate-700 dark:border-slate-700 dark:text-slate-300'
                    }`}
                  >
                    {o === 'RESISTED' ? 'Resisted' : 'Slipped'}
                  </button>
                ))}
              </div>
            </div>
          </div>

          <div>
            <label htmlFor="craving-note" className="block text-sm font-medium">
              Note (optional)
            </label>
            <textarea
              id="craving-note"
              rows={2}
              value={note}
              onChange={(e) => setNote(e.target.value)}
              placeholder="What happened right before the urge?"
              className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-950"
            />
          </div>
        </div>

        <div className="mt-6 flex justify-end gap-3">
          <button
            type="button"
            onClick={onClose}
            className="min-h-[44px] rounded-xl border border-slate-200 px-4 text-sm font-medium text-slate-700 dark:border-slate-700 dark:text-slate-300"
          >
            Cancel
          </button>
          <button
            type="button"
            onClick={() =>
              onSubmit({
                intensity,
                triggers: selectedTriggers.length > 0 ? selectedTriggers : ['General'],
                mood,
                copingTool,
                note: note.trim(),
                outcome,
              })
            }
            className="min-h-[44px] rounded-xl bg-teal-700 px-5 text-sm font-semibold text-white hover:bg-teal-800"
          >
            Save Craving
          </button>
        </div>
      </div>
    </div>
  );
}

function SlipModal({
  onClose,
  onSingleSlip,
  onFullReset,
}: {
  onClose: () => void;
  onSingleSlip: (units: number, trigger: string, reflection: string) => void;
  onFullReset: (trigger: string, reflection: string) => void;
}) {
  const [units, setUnits] = useState(1);
  const [trigger, setTrigger] = useState('Stress');
  const [reflection, setReflection] = useState('');

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 p-4 backdrop-blur-sm"
      role="dialog"
      aria-modal="true"
      aria-label="Compassionate Slip Handler"
    >
      <div className="amoled-surface w-full max-w-lg rounded-2xl border border-slate-200 bg-white p-6 shadow-xl dark:border-slate-800 dark:bg-slate-900">
        <div className="flex items-center justify-between">
          <h3 className="text-lg font-semibold text-slate-900 dark:text-slate-100">
            Compassionate Slip Check-In
          </h3>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close slip dialog"
            className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <p className="mt-2 text-sm leading-relaxed text-slate-600 dark:text-slate-400">
          One slip never erases the days and health progress you earned. Log a{' '}
          <strong>Single Slip</strong> to keep your cumulative timer, or choose{' '}
          <strong>Archive & Full Reset</strong> to save this attempt into Quit History and start a clean clock.
        </p>

        <div className="mt-4 space-y-3">
          <div>
            <label htmlFor="slip-trigger" className="block text-sm font-medium">
              Primary trigger
            </label>
            <input
              id="slip-trigger"
              type="text"
              value={trigger}
              onChange={(e) => setTrigger(e.target.value)}
              className="mt-1 w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-950"
            />
          </div>
          <div>
            <label htmlFor="slip-units" className="flex justify-between text-sm font-medium">
              <span>Units consumed</span>
              <span className="font-mono-tabular font-semibold">{units}</span>
            </label>
            <input
              id="slip-units"
              type="range"
              min={1}
              max={20}
              value={units}
              onChange={(e) => setUnits(Number(e.target.value))}
              className="mt-1 w-full accent-rose-600"
            />
          </div>
          <div>
            <label htmlFor="slip-reflection" className="block text-sm font-medium">
              What will help next time?
            </label>
            <textarea
              id="slip-reflection"
              rows={2}
              value={reflection}
              onChange={(e) => setReflection(e.target.value)}
              placeholder="Turn this moment into useful data..."
              className="mt-1 w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-950"
            />
          </div>
        </div>

        <div className="mt-6 flex flex-col gap-2.5 sm:flex-row sm:justify-end">
          <button
            type="button"
            onClick={() => onFullReset(trigger.trim() || 'General', reflection.trim())}
            className="min-h-[44px] rounded-xl border border-rose-300 px-4 text-sm font-semibold text-rose-700 hover:bg-rose-50 dark:border-rose-800 dark:text-rose-400 dark:hover:bg-rose-950/40"
          >
            Archive & Full Reset
          </button>
          <button
            type="button"
            onClick={() => onSingleSlip(units, trigger.trim() || 'General', reflection.trim())}
            className="min-h-[44px] rounded-xl bg-teal-700 px-5 text-sm font-semibold text-white hover:bg-teal-800"
          >
            Single Slip (Keep Timer)
          </button>
        </div>
      </div>
    </div>
  );
}
