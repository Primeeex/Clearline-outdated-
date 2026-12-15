import { useState } from 'react';
import { CheckCircle2, ChevronDown, ChevronUp, Share2 } from 'lucide-react';
import { MilestoneStatus } from '../lib/types';

interface HealthTimelineProps {
  milestones: MilestoneStatus[];
  onShareMilestone: (headline: string, subtitle: string) => void;
}

export function HealthTimeline({ milestones, onShareMilestone }: HealthTimelineProps) {
  const [expandedId, setExpandedId] = useState<string | null>(milestones[0]?.milestone.id ?? null);
  const unlockedCount = milestones.filter((m) => m.isUnlocked).length;

  return (
    <div className="space-y-6">
      <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="text-xs font-semibold text-teal-700 dark:text-teal-400">
              WHO · CDC · American Cancer Society Benchmarks
            </p>
            <h1 className="mt-1 text-2xl font-bold tracking-tight text-slate-900 dark:text-slate-100">
              Health Recovery Timeline
            </h1>
          </div>
          <p className="font-mono-tabular text-sm font-semibold text-emerald-700 dark:text-emerald-400">
            {unlockedCount} of {milestones.length} milestones reached
          </p>
        </div>
        <div className="mt-4 h-2 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
          <div
            className="h-full rounded-full bg-emerald-600 transition-all duration-300 dark:bg-emerald-400"
            style={{ width: `${(unlockedCount / milestones.length) * 100}%` }}
          />
        </div>
      </section>

      <div className="grid gap-4 lg:grid-cols-2">
        {milestones.map((item) => {
          const isOpen = expandedId === item.milestone.id;
          const pct = Math.round(item.progress * 100);
          const dateStr = new Date(item.unlockTimestampMillis).toLocaleString(undefined, {
            month: 'short',
            day: 'numeric',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit',
          });

          return (
            <article
              key={item.milestone.id}
              className="amoled-surface rounded-2xl border border-slate-200 bg-white p-5 transition-colors dark:border-slate-800 dark:bg-slate-900"
            >
              <div className="flex items-start justify-between gap-3">
                <div className="min-w-0 flex-1">
                  <div className="flex items-center gap-2 text-xs font-semibold">
                    {item.isUnlocked && (
                      <CheckCircle2 className="h-4 w-4 shrink-0 text-emerald-600 dark:text-emerald-400" />
                    )}
                    <span
                      className={
                        item.isUnlocked
                          ? 'text-emerald-700 dark:text-emerald-400'
                          : 'text-teal-700 dark:text-teal-400'
                      }
                    >
                      {item.milestone.timeframeLabel}
                    </span>
                    <span aria-hidden="true" className="text-slate-400">
                      ·
                    </span>
                    <span className="font-mono-tabular text-slate-600 dark:text-slate-300">{pct}%</span>
                  </div>
                  <h2 className="mt-1 text-base font-semibold text-slate-900 dark:text-slate-100">
                    {item.milestone.title}
                  </h2>
                </div>

                <button
                  type="button"
                  onClick={() => setExpandedId(isOpen ? null : item.milestone.id)}
                  aria-expanded={isOpen}
                  aria-label={`${isOpen ? 'Collapse' : 'Expand'} science details for ${item.milestone.title}`}
                  className="flex min-h-[44px] min-w-[44px] shrink-0 items-center justify-center rounded-xl text-slate-500 hover:bg-slate-100 hover:text-slate-900 dark:text-slate-400 dark:hover:bg-slate-800 dark:hover:text-slate-100"
                >
                  {isOpen ? <ChevronUp className="h-5 w-5" /> : <ChevronDown className="h-5 w-5" />}
                </button>
              </div>

              <div className="mt-3 h-1.5 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
                <div
                  className={`h-full rounded-full transition-all duration-300 ${
                    item.isUnlocked ? 'bg-emerald-600 dark:bg-emerald-400' : 'bg-teal-700 dark:bg-teal-400'
                  }`}
                  style={{ width: `${pct}%` }}
                />
              </div>

              <p className="mt-3 text-sm leading-relaxed text-slate-600 dark:text-slate-400">
                {item.milestone.summary}
              </p>

              <p className="mt-2 text-xs text-slate-500 dark:text-slate-400">
                {item.isUnlocked ? 'Unlocked' : 'Target'}: {dateStr}
              </p>

              {isOpen && (
                <div className="mt-4 space-y-3 border-t border-slate-100 pt-4 dark:border-slate-800">
                  <p className="text-sm leading-relaxed text-slate-700 dark:text-slate-300">
                    {item.milestone.scienceNote}
                  </p>
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <span className="text-xs text-slate-500 dark:text-slate-400">
                      Reference: {item.milestone.sourceCitation}
                    </span>
                    <button
                      type="button"
                      onClick={() =>
                        onShareMilestone(
                          `${item.milestone.timeframeLabel}: ${item.milestone.title}`,
                          item.milestone.summary,
                        )
                      }
                      className="inline-flex min-h-[40px] items-center gap-2 rounded-xl border border-slate-200 px-3.5 py-2 text-xs font-semibold text-slate-800 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800 whitespace-nowrap"
                    >
                      <Share2 className="h-3.5 w-3.5" />
                      Share Milestone Card
                    </button>
                  </div>
                </div>
              )}
            </article>
          );
        })}
      </div>

      <p className="text-xs leading-relaxed text-slate-500 dark:text-slate-400">
        Medical Disclaimer: Health recovery timelines and physiological estimates are educational benchmarks derived
        from published World Health Organization, CDC, and American Cancer Society research. They do not constitute
        medical advice, diagnosis, or treatment. Consult a qualified clinician for personalized guidance.
      </p>
    </div>
  );
}
