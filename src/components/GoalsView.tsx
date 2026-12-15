import { FormEvent, useState } from 'react';
import { Award, CheckCircle2, Plus, Share2, Trash2, X } from 'lucide-react';
import { computeCompoundInvestmentValue } from '../lib/quitStats';
import { AchievementCategory, AchievementProgress, QuitStats, RewardGoalRecord } from '../lib/types';

interface GoalsViewProps {
  currencySymbol: string;
  stats: QuitStats;
  rewards: RewardGoalRecord[];
  availableRewardBudget: number;
  achievements: AchievementProgress[];
  onAddReward: (title: string, cost: number, category: string) => void;
  onToggleClaim: (id: string) => void;
  onDeleteReward: (id: string) => void;
  onShareBadge: (headline: string, subtitle: string) => void;
}

const CATEGORY_LABELS: Record<AchievementCategory, string> = {
  TIME_SMOKE_FREE: 'Time Smoke-Free',
  MONEY_SAVED: 'Money Saved',
  UNITS_AVOIDED: 'Units Avoided',
  CRAVINGS_DEFEATED: 'Cravings Defeated',
  DAILY_PLEDGES: 'Daily Pledges',
  MINDFULNESS: 'Journaling & CBT',
};

export function GoalsView({
  currencySymbol,
  stats,
  rewards,
  availableRewardBudget,
  achievements,
  onAddReward,
  onToggleClaim,
  onDeleteReward,
  onShareBadge,
}: GoalsViewProps) {
  const [section, setSection] = useState<'finance' | 'badges'>('finance');
  const [annualReturn, setAnnualReturn] = useState(7.5);
  const [badgeFilter, setBadgeFilter] = useState<AchievementCategory | 'ALL'>('ALL');
  const [showAddReward, setShowAddReward] = useState(false);

  const [newTitle, setNewTitle] = useState('');
  const [newCost, setNewCost] = useState('');
  const [newCat, setNewCat] = useState('Treat');
  const [formError, setFormError] = useState('');

  const unlockedCount = achievements.filter((a) => a.isUnlocked).length;
  const daily = stats.dailySavingsRate;

  const handleRewardSubmit = (e: FormEvent) => {
    e.preventDefault();
    const parsedCost = Number(newCost);
    if (!newTitle.trim()) {
      setFormError('Enter a reward name.');
      return;
    }
    if (!Number.isFinite(parsedCost) || parsedCost <= 0) {
      setFormError('Enter a valid cost above 0.');
      return;
    }
    onAddReward(newTitle.trim(), parsedCost, newCat.trim() || 'Treat');
    setNewTitle('');
    setNewCost('');
    setNewCat('Treat');
    setFormError('');
    setShowAddReward(false);
  };

  const filteredBadges =
    badgeFilter === 'ALL' ? achievements : achievements.filter((a) => a.definition.category === badgeFilter);

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-slate-900 dark:text-slate-100">
            Savings, Rewards & Achievements
          </h1>
          <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
            Turn daily smoke-free discipline into tangible wealth and milestone badges.
          </p>
        </div>

        <div className="inline-flex rounded-xl bg-slate-100 p-1 dark:bg-slate-800">
          <button
            type="button"
            onClick={() => setSection('finance')}
            className={`min-h-[40px] rounded-lg px-4 text-xs font-semibold transition-colors whitespace-nowrap ${
              section === 'finance'
                ? 'bg-white text-slate-900 shadow-sm dark:bg-slate-900 dark:text-slate-100'
                : 'text-slate-600 dark:text-slate-400'
            }`}
          >
            Savings & Wishlist
          </button>
          <button
            type="button"
            onClick={() => setSection('badges')}
            className={`min-h-[40px] rounded-lg px-4 text-xs font-semibold transition-colors whitespace-nowrap ${
              section === 'badges'
                ? 'bg-white text-slate-900 shadow-sm dark:bg-slate-900 dark:text-slate-100'
                : 'text-slate-600 dark:text-slate-400'
            }`}
          >
            Achievements ({unlockedCount}/{achievements.length})
          </button>
        </div>
      </div>

      {section === 'finance' ? (
        <div className="space-y-6">
          <div className="grid gap-6 lg:grid-cols-2">
            {/* Projections */}
            <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
              <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
                Smoke-Free Savings Projections
              </h2>
              <dl className="mt-4 divide-y divide-slate-100 text-sm dark:divide-slate-800">
                {[
                  { label: 'Daily', val: daily },
                  { label: 'Weekly', val: daily * 7 },
                  { label: 'Monthly', val: daily * 30.44 },
                  { label: '1 Year', val: daily * 365.25 },
                  { label: '5 Years', val: daily * 365.25 * 5 },
                  { label: '10 Years', val: daily * 365.25 * 10 },
                ].map((row) => (
                  <div key={row.label} className="flex items-center justify-between py-2.5">
                    <dt className="text-slate-600 dark:text-slate-400">{row.label}</dt>
                    <dd className="font-mono-tabular font-semibold text-slate-900 dark:text-slate-100">
                      {currencySymbol}
                      {row.val.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                    </dd>
                  </div>
                ))}
              </dl>
            </section>

            {/* Compound Investment Simulator */}
            <section className="amoled-surface flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
              <div>
                <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
                  Compound Investment Simulator
                </h2>
                <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
                  See how your smoke-free savings could compound if invested monthly.
                </p>

                <div className="mt-5">
                  <label htmlFor="annual-return-slider" className="flex justify-between text-sm font-medium">
                    <span>Expected annual return</span>
                    <span className="font-mono-tabular font-bold text-teal-700 dark:text-teal-400">
                      {annualReturn.toFixed(1)}%
                    </span>
                  </label>
                  <input
                    id="annual-return-slider"
                    type="range"
                    min={5}
                    max={10}
                    step={0.5}
                    value={annualReturn}
                    onChange={(e) => setAnnualReturn(Number(e.target.value))}
                    className="mt-2 w-full accent-teal-700"
                  />
                </div>
              </div>

              <div className="mt-6 grid grid-cols-3 gap-3">
                {[5, 10, 20].map((yrs) => {
                  const fv = computeCompoundInvestmentValue(daily, annualReturn, yrs);
                  return (
                    <div
                      key={yrs}
                      className="rounded-xl border border-slate-100 bg-slate-50 p-3.5 dark:border-slate-800 dark:bg-slate-950"
                    >
                      <p className="text-xs text-slate-500 dark:text-slate-400">{yrs} Years</p>
                      <p className="mt-1 font-mono-tabular text-lg font-bold text-emerald-700 dark:text-emerald-400">
                        {currencySymbol}
                        {Math.round(fv).toLocaleString()}
                      </p>
                    </div>
                  );
                })}
              </div>
            </section>
          </div>

          {/* Reward Wishlist */}
          <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
            <div className="flex flex-wrap items-center justify-between gap-4">
              <div>
                <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
                  Reward Wishlist (&ldquo;Treat Yourself&rdquo;)
                </h2>
                <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
                  Available unspent savings budget:{' '}
                  <strong className="font-mono-tabular text-teal-700 dark:text-teal-400">
                    {currencySymbol}
                    {availableRewardBudget.toFixed(2)}
                  </strong>
                </p>
              </div>
              <button
                type="button"
                onClick={() => setShowAddReward(true)}
                className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-teal-700 px-4 py-2 text-sm font-semibold text-white hover:bg-teal-800 whitespace-nowrap"
              >
                <Plus className="h-4 w-4" />
                Add Reward
              </button>
            </div>

            {rewards.length === 0 ? (
              <p className="mt-4 text-sm text-slate-500 dark:text-slate-400">
                Add a concrete reward (like headphones, a weekend trip, or new running shoes) to watch your savings
                fund it in real time.
              </p>
            ) : (
              <div className="mt-5 grid gap-4 md:grid-cols-2">
                {rewards.map((goal) => {
                  const pct = goal.claimed
                    ? 100
                    : Math.min(100, Math.round((availableRewardBudget / goal.cost) * 100));
                  return (
                    <div
                      key={goal.id}
                      className="rounded-xl border border-slate-200 p-4 dark:border-slate-800"
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div>
                          <p className="text-xs text-slate-500 dark:text-slate-400">
                            {goal.category} · {currencySymbol}
                            {goal.cost.toFixed(2)}
                          </p>
                          <h3 className="mt-0.5 text-base font-semibold text-slate-900 dark:text-slate-100">
                            {goal.title}
                          </h3>
                        </div>
                        <button
                          type="button"
                          onClick={() => onDeleteReward(goal.id)}
                          aria-label={`Delete reward ${goal.title}`}
                          className="flex min-h-[40px] min-w-[40px] items-center justify-center rounded-lg text-slate-400 hover:bg-slate-100 hover:text-rose-600 dark:hover:bg-slate-800"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>

                      <div className="mt-3 h-1.5 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
                        <div
                          className={`h-full rounded-full ${
                            goal.claimed ? 'bg-emerald-600 dark:bg-emerald-400' : 'bg-teal-700 dark:bg-teal-400'
                          }`}
                          style={{ width: `${pct}%` }}
                        />
                      </div>

                      <div className="mt-3 flex items-center justify-between">
                        <span className="font-mono-tabular text-xs font-semibold text-slate-600 dark:text-slate-400">
                          {goal.claimed ? 'Claimed' : `${pct}% funded`}
                        </span>
                        <button
                          type="button"
                          onClick={() => onToggleClaim(goal.id)}
                          className="min-h-[38px] rounded-lg border border-slate-200 px-3 text-xs font-semibold text-slate-800 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
                        >
                          {goal.claimed ? 'Move to Active' : 'Mark Claimed'}
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        </div>
      ) : (
        <div className="space-y-5">
          <div className="flex flex-wrap gap-2">
            <button
              type="button"
              onClick={() => setBadgeFilter('ALL')}
              className={`min-h-[38px] rounded-xl border px-3.5 text-xs font-semibold ${
                badgeFilter === 'ALL'
                  ? 'border-teal-700 bg-teal-700 text-white'
                  : 'border-slate-200 text-slate-700 dark:border-slate-700 dark:text-slate-300'
              }`}
            >
              All ({achievements.length})
            </button>
            {(Object.keys(CATEGORY_LABELS) as AchievementCategory[]).map((cat) => (
              <button
                key={cat}
                type="button"
                onClick={() => setBadgeFilter(cat)}
                className={`min-h-[38px] rounded-xl border px-3.5 text-xs font-semibold ${
                  badgeFilter === cat
                    ? 'border-teal-700 bg-teal-700 text-white'
                    : 'border-slate-200 text-slate-700 dark:border-slate-700 dark:text-slate-300'
                }`}
              >
                {CATEGORY_LABELS[cat]}
              </button>
            ))}
          </div>

          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {filteredBadges.map((item) => {
              const pct = Math.round(item.progress * 100);
              return (
                <article
                  key={item.definition.id}
                  className="amoled-surface flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900"
                >
                  <div>
                    <div className="flex items-start justify-between gap-2">
                      <div className="flex items-center gap-2 text-xs font-semibold">
                        {item.isUnlocked ? (
                          <CheckCircle2 className="h-4 w-4 text-emerald-600 dark:text-emerald-400" />
                        ) : (
                          <Award className="h-4 w-4 text-slate-400" />
                        )}
                        <span className="text-slate-500 dark:text-slate-400">
                          {CATEGORY_LABELS[item.definition.category]}
                        </span>
                      </div>
                      {item.isUnlocked && (
                        <button
                          type="button"
                          onClick={() =>
                            onShareBadge(
                              `Badge Unlocked: ${item.definition.title}`,
                              item.definition.description,
                            )
                          }
                          aria-label={`Share ${item.definition.title}`}
                          className="flex h-9 w-9 items-center justify-center rounded-lg text-slate-500 hover:bg-slate-100 hover:text-teal-700 dark:hover:bg-slate-800"
                        >
                          <Share2 className="h-4 w-4" />
                        </button>
                      )}
                    </div>
                    <h3 className="mt-2 text-base font-semibold text-slate-900 dark:text-slate-100">
                      {item.definition.title}
                    </h3>
                    <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
                      {item.definition.description}
                    </p>
                  </div>

                  <div className="mt-4">
                    <div className="flex justify-between text-xs font-mono-tabular text-slate-500 dark:text-slate-400">
                      <span>{item.isUnlocked ? 'Unlocked' : 'In progress'}</span>
                      <span>{pct}%</span>
                    </div>
                    <div className="mt-1.5 h-1.5 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
                      <div
                        className={`h-full rounded-full ${
                          item.isUnlocked ? 'bg-emerald-600 dark:bg-emerald-400' : 'bg-teal-700 dark:bg-teal-400'
                        }`}
                        style={{ width: `${pct}%` }}
                      />
                    </div>
                  </div>
                </article>
              );
            })}
          </div>
        </div>
      )}

      {/* Add Reward Dialog */}
      {showAddReward && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 p-4 backdrop-blur-sm"
          role="dialog"
          aria-modal="true"
          aria-label="Add Reward Goal"
        >
          <form
            onSubmit={handleRewardSubmit}
            className="amoled-surface w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-xl dark:border-slate-800 dark:bg-slate-900"
          >
            <div className="flex items-center justify-between">
              <h3 className="text-lg font-semibold text-slate-900 dark:text-slate-100">New Reward Goal</h3>
              <button
                type="button"
                onClick={() => setShowAddReward(false)}
                aria-label="Close reward dialog"
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <div className="mt-4 space-y-3">
              <div>
                <label htmlFor="reward-title" className="block text-sm font-medium">
                  Reward name
                </label>
                <input
                  id="reward-title"
                  type="text"
                  value={newTitle}
                  onChange={(e) => setNewTitle(e.target.value)}
                  placeholder="e.g. Weekend Cabin Getaway"
                  className="mt-1 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm dark:border-slate-700 dark:bg-slate-950"
                />
              </div>
              <div>
                <label htmlFor="reward-cost" className="block text-sm font-medium">
                  Target cost ({currencySymbol})
                </label>
                <input
                  id="reward-cost"
                  type="number"
                  step="0.01"
                  value={newCost}
                  onChange={(e) => setNewCost(e.target.value)}
                  placeholder="250"
                  className="mt-1 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm font-mono-tabular dark:border-slate-700 dark:bg-slate-950"
                />
              </div>
              <div>
                <label htmlFor="reward-cat" className="block text-sm font-medium">
                  Category
                </label>
                <input
                  id="reward-cat"
                  type="text"
                  value={newCat}
                  onChange={(e) => setNewCat(e.target.value)}
                  placeholder="Travel, Tech, Fitness..."
                  className="mt-1 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm dark:border-slate-700 dark:bg-slate-950"
                />
              </div>
              {formError && <p className="text-xs font-medium text-rose-600">{formError}</p>}
            </div>

            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setShowAddReward(false)}
                className="min-h-[44px] rounded-xl border border-slate-200 px-4 text-sm font-medium dark:border-slate-700"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="min-h-[44px] rounded-xl bg-teal-700 px-5 text-sm font-semibold text-white hover:bg-teal-800"
              >
                Save Reward
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
