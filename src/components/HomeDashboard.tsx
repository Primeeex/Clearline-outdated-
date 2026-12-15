import { useState } from 'react';
import { CheckCircle2, ChevronRight, Info, ShieldAlert, X } from 'lucide-react';
import { formatDurationCompact } from '../lib/quitStats';
import { DailyPledgeRecord, MilestoneStatus, PRODUCT_META, QuitProfile, QuitStats } from '../lib/types';

interface HomeDashboardProps {
  profile: QuitProfile;
  stats: QuitStats;
  nextMilestone: MilestoneStatus;
  todayPledge: DailyPledgeRecord | null;
  pledgeStreak: number;
  onCommitPledge: () => void;
  onSaveEveningReflection: (reflection: string) => void;
  onLogTaperSmoke: () => void;
  onOpenHealth: () => void;
  onOpenSos: () => void;
}

export function HomeDashboard({
  profile,
  stats,
  nextMilestone,
  todayPledge,
  pledgeStreak,
  onCommitPledge,
  onSaveEveningReflection,
  onLogTaperSmoke,
  onOpenHealth,
  onOpenSos,
}: HomeDashboardProps) {
  const [showFormulaInfo, setShowFormulaInfo] = useState(false);
  const [reflectionDraft, setReflectionDraft] = useState(todayPledge?.eveningReflection ?? '');

  const product = PRODUCT_META[profile.productType];
  const dur = stats.duration;
  const committed = Boolean(todayPledge?.morningCommittedAtMillis);

  const ringRadius = 34;
  const ringCircumference = 2 * Math.PI * ringRadius;
  const ringOffset = ringCircumference * (1 - nextMilestone.progress);

  const remainingTaper = Math.max(0, stats.taperAllowanceToday - stats.taperSmokedToday);

  return (
    <div className="space-y-6">
      {/* Primary Smoke-Free Clock Hero */}
      <section className="rounded-2xl bg-gradient-to-br from-teal-800 via-teal-700 to-emerald-800 p-6 text-white shadow-sm sm:p-8">
        <div className="flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
          <div>
            <p className="text-sm font-medium text-teal-100">
              {dur.isFuture ? 'Pre-Quit Preparation Countdown' : 'Smoke-Free Elapsed Time'} ·{' '}
              {profile.quitMode === 'COLD_TURKEY' ? 'Cold Turkey' : 'Gradual Taper'}
            </p>
            <div
              data-testid="live-smoke-free-clock"
              className="mt-2 font-mono-tabular text-3xl font-bold tracking-tight sm:text-5xl"
            >
              {dur.years > 0 && <span>{dur.years}y </span>}
              {(dur.months > 0 || dur.years > 0) && <span>{dur.months}m </span>}
              <span>{dur.days}d </span>
              <span>
                {String(dur.hours).padStart(2, '0')}:{String(dur.minutes).padStart(2, '0')}:
                {String(dur.seconds).padStart(2, '0')}
              </span>
            </div>
            <p className="mt-4 max-w-2xl text-sm leading-relaxed text-teal-50/90">
              &ldquo;{profile.personalLetter}&rdquo;
            </p>
          </div>

          <div className="flex shrink-0 flex-wrap items-center gap-3">
            <button
              type="button"
              onClick={onOpenSos}
              className="inline-flex min-h-[48px] items-center gap-2 rounded-xl bg-rose-600 px-5 py-2.5 text-sm font-semibold text-white shadow-sm transition-colors hover:bg-rose-700 whitespace-nowrap"
            >
              <ShieldAlert className="h-4 w-4" />
              Craving SOS Toolkit
            </button>
          </div>
        </div>
      </section>

      {/* Core Metric Grid */}
      <section aria-label="Core recovery metrics" className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
        <div className="amoled-surface rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <p className="text-xs font-medium text-slate-500 dark:text-slate-400">Money Saved</p>
          <p className="mt-2 font-mono-tabular text-2xl font-bold text-slate-900 dark:text-slate-100">
            {profile.currencySymbol}
            {stats.moneySaved.toFixed(2)}
          </p>
          <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
            {profile.currencySymbol}
            {stats.dailySavingsRate.toFixed(2)} per day
          </p>
        </div>

        <div className="amoled-surface rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <p className="text-xs font-medium text-slate-500 dark:text-slate-400">
            {product.unitPlural.charAt(0).toUpperCase() + product.unitPlural.slice(1)} Avoided
          </p>
          <p className="mt-2 font-mono-tabular text-2xl font-bold text-slate-900 dark:text-slate-100">
            {Math.floor(stats.unitsAvoided).toLocaleString()}
          </p>
          <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
            Baseline {profile.unitsPerDay}/day
          </p>
        </div>

        <div className="amoled-surface rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <div className="flex items-center justify-between gap-2">
            <p className="text-xs font-medium text-slate-500 dark:text-slate-400">Life Regained</p>
            <button
              type="button"
              onClick={() => setShowFormulaInfo(true)}
              aria-label="Life regained calculation formula"
              className="flex h-7 w-7 items-center justify-center rounded-lg text-slate-400 transition-colors hover:bg-slate-100 hover:text-slate-700 dark:hover:bg-slate-800 dark:hover:text-slate-200"
            >
              <Info className="h-4 w-4" />
            </button>
          </div>
          <p className="mt-1 font-mono-tabular text-2xl font-bold text-emerald-700 dark:text-emerald-400">
            {formatDurationCompact(stats.lifeRegainedMinutes)}
          </p>
          <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">11 min / unit estimate</p>
        </div>

        <div className="amoled-surface rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <p className="text-xs font-medium text-slate-500 dark:text-slate-400">Time Reclaimed</p>
          <p className="mt-2 font-mono-tabular text-2xl font-bold text-slate-900 dark:text-slate-100">
            {formatDurationCompact(stats.timeReclaimedMinutes)}
          </p>
          <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
            {profile.minutesPerUnit} min per session
          </p>
        </div>

        <div className="amoled-surface rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <p className="text-xs font-medium text-slate-500 dark:text-slate-400">Nicotine & Tar Avoided</p>
          <p className="mt-2 font-mono-tabular text-xl font-bold text-slate-900 dark:text-slate-100">
            {stats.nicotineAvoidedMg.toFixed(1)} mg
          </p>
          <p className="mt-1 font-mono-tabular text-xs text-slate-500 dark:text-slate-400">
            {stats.tarAvoidedGrams.toFixed(2)} g tar avoided
          </p>
        </div>
      </section>

      {/* Two-Column Action Row: Next Milestone + Daily Pledge */}
      <div className="grid gap-6 lg:grid-cols-2">
        {/* Next Health Milestone Card */}
        <section className="amoled-surface flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <div className="flex items-start gap-5">
            <div className="relative flex h-20 w-20 shrink-0 items-center justify-center">
              <svg className="h-20 w-20 -rotate-90" viewBox="0 0 80 80" aria-hidden="true">
                <circle
                  cx="40"
                  cy="40"
                  r={ringRadius}
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="7"
                  className="text-slate-100 dark:text-slate-800"
                />
                <circle
                  cx="40"
                  cy="40"
                  r={ringRadius}
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="7"
                  strokeLinecap="round"
                  strokeDasharray={ringCircumference}
                  strokeDashoffset={ringOffset}
                  className="text-teal-700 transition-all duration-300 dark:text-teal-400"
                />
              </svg>
              <span className="absolute font-mono-tabular text-sm font-bold text-slate-900 dark:text-slate-100">
                {Math.round(nextMilestone.progress * 100)}%
              </span>
            </div>

            <div className="min-w-0 flex-1">
              <p className="text-xs font-semibold text-teal-700 dark:text-teal-400">
                Next Health Milestone · {nextMilestone.milestone.timeframeLabel}
              </p>
              <h2 className="mt-1 text-lg font-semibold text-slate-900 dark:text-slate-100">
                {nextMilestone.milestone.title}
              </h2>
              <p className="mt-1.5 text-sm leading-relaxed text-slate-600 dark:text-slate-400">
                {nextMilestone.milestone.summary}
              </p>
            </div>
          </div>

          <div className="mt-5 flex items-center justify-between border-t border-slate-100 pt-4 dark:border-slate-800">
            <span className="text-xs text-slate-500 dark:text-slate-400">
              Source: {nextMilestone.milestone.sourceCitation}
            </span>
            <button
              type="button"
              onClick={onOpenHealth}
              className="inline-flex min-h-[40px] items-center gap-1 text-sm font-semibold text-teal-700 hover:text-teal-800 dark:text-teal-400 dark:hover:text-teal-300 whitespace-nowrap"
            >
              View 14 milestones
              <ChevronRight className="h-4 w-4" />
            </button>
          </div>
        </section>

        {/* Daily Pledge Card */}
        <section className="amoled-surface flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <div>
            <div className="flex items-center justify-between gap-4">
              <h2 className="text-lg font-semibold text-slate-900 dark:text-slate-100">Daily Pledge</h2>
              <span className="font-mono-tabular text-xs font-semibold text-emerald-700 dark:text-emerald-400">
                {pledgeStreak}-day streak
              </span>
            </div>
            <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
              A single morning commitment significantly reduces impulsive afternoon decisions.
            </p>
          </div>

          {!committed ? (
            <div className="mt-5">
              <button
                type="button"
                onClick={onCommitPledge}
                className="min-h-[48px] w-full rounded-xl bg-teal-700 px-5 py-3 text-sm font-semibold text-white transition-colors hover:bg-teal-800"
              >
                I commit to staying smoke-free today
              </button>
            </div>
          ) : (
            <div className="mt-5 space-y-3">
              <div className="flex items-center gap-2 text-sm font-medium text-emerald-700 dark:text-emerald-400">
                <CheckCircle2 className="h-4 w-4 shrink-0" />
                <span>Committed for today. Close your evening with a short reflection below.</span>
              </div>
              <label htmlFor="evening-reflection" className="sr-only">
                Evening reflection
              </label>
              <textarea
                id="evening-reflection"
                rows={2}
                value={reflectionDraft}
                onChange={(e) => setReflectionDraft(e.target.value)}
                placeholder="What helped you stay steady today?"
                className="w-full rounded-xl border border-slate-200 bg-slate-50 px-3.5 py-2.5 text-sm text-slate-900 focus:border-teal-700 focus:bg-white focus:outline-none dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100"
              />
              <button
                type="button"
                onClick={() => onSaveEveningReflection(reflectionDraft.trim())}
                className="min-h-[44px] rounded-xl border border-slate-200 px-4 py-2 text-sm font-semibold text-slate-800 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
              >
                Save Evening Reflection
              </button>
            </div>
          )}
        </section>
      </div>

      {/* Gradual Taper Mode Card */}
      {profile.quitMode === 'GRADUAL_TAPER' && (
        <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <p className="text-xs font-semibold text-teal-700 dark:text-teal-400">
                Gradual Taper Pacing · {profile.taperCurve === 'LINEAR' ? 'Linear Curve' : 'Weekly Step-Down'}
              </p>
              <h2 className="mt-1 text-lg font-semibold text-slate-900 dark:text-slate-100">
                {remainingTaper} of {stats.taperAllowanceToday} {product.unitPlural} remaining today
              </h2>
              <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
                {stats.taperCooldownMinutes > 0
                  ? `Recommended cooldown before next session: ${stats.taperCooldownMinutes} minutes.`
                  : 'Cooldown complete — or delay with SOS to finish ahead of schedule.'}
              </p>
            </div>
            <div className="flex items-center gap-3 shrink-0">
              <button
                type="button"
                onClick={onLogTaperSmoke}
                className="min-h-[44px] rounded-xl border border-slate-200 px-4 py-2 text-sm font-semibold text-slate-800 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800 whitespace-nowrap"
              >
                + Log Smoke
              </button>
              <button
                type="button"
                onClick={onOpenSos}
                className="min-h-[44px] rounded-xl bg-teal-700 px-4 py-2 text-sm font-semibold text-white hover:bg-teal-800 whitespace-nowrap"
              >
                Delay with SOS
              </button>
            </div>
          </div>
        </section>
      )}

      {/* Life Regained Formula Dialog */}
      {showFormulaInfo && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 p-4 backdrop-blur-sm"
          role="dialog"
          aria-modal="true"
          aria-label="Life Regained Formula"
        >
          <div className="amoled-surface w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-xl dark:border-slate-800 dark:bg-slate-900">
            <div className="flex items-center justify-between">
              <h3 className="text-lg font-semibold text-slate-900 dark:text-slate-100">
                How Life Regained Is Calculated
              </h3>
              <button
                type="button"
                onClick={() => setShowFormulaInfo(false)}
                aria-label="Close formula dialog"
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            <p className="mt-3 text-sm leading-relaxed text-slate-600 dark:text-slate-300">
              Clearline uses the widely cited British Medical Journal epidemiological estimate of roughly{' '}
              <strong className="font-semibold text-slate-900 dark:text-slate-100">11 minutes per cigarette</strong>:
            </p>
            <p className="mt-3 rounded-xl bg-slate-100 p-3 font-mono-tabular text-xs text-slate-800 dark:bg-slate-800 dark:text-slate-200">
              Life Regained = Units Avoided × 11 minutes
            </p>
            <p className="mt-3 text-xs leading-relaxed text-slate-500 dark:text-slate-400">
              This metric is a population-level educational estimate and is not individualized medical advice.
            </p>
            <div className="mt-5 flex justify-end">
              <button
                type="button"
                onClick={() => setShowFormulaInfo(false)}
                className="min-h-[44px] rounded-xl bg-teal-700 px-5 py-2 text-sm font-semibold text-white hover:bg-teal-800"
              >
                Understood
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
