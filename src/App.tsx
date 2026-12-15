/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useEffect, useMemo, useState } from 'react';
import {
  BookOpen,
  ClipboardList,
  HeartPulse,
  Home,
  Settings,
  ShieldAlert,
  Trophy,
} from 'lucide-react';
import { GoalsView } from './components/GoalsView';
import { HealthTimeline } from './components/HealthTimeline';
import { HomeDashboard } from './components/HomeDashboard';
import { JournalView } from './components/JournalView';
import { LearnView } from './components/LearnView';
import { OnboardingFlow } from './components/OnboardingFlow';
import { SettingsView } from './components/SettingsView';
import { ShareMilestoneModal } from './components/ShareMilestoneModal';
import { SosToolkit } from './components/SosToolkit';
import { getChallengeForDate } from './lib/cbtData';
import {
  computePledgeStreak,
  computeQuitStats,
  evaluateAchievements,
  evaluateMilestones,
  getNextMilestone,
  todayDateKey,
} from './lib/quitStats';
import {
  clearPersistedState,
  createInitialEmptyState,
  loadPersistedState,
  savePersistedState,
} from './lib/storage';
import { ClearlineAppState, MainTab } from './lib/types';

export default function App() {
  const [state, setState] = useState<ClearlineAppState>(() => loadPersistedState());
  const [nowMillis, setNowMillis] = useState(() => Date.now());
  const [activeTab, setActiveTab] = useState<MainTab>('home');
  const [sosOpen, setSosOpen] = useState(false);
  const [editingProfile, setEditingProfile] = useState(false);
  const [shareCard, setShareCard] = useState<{ headline: string; subtitle: string } | null>(null);
  const [toast, setToast] = useState<string | null>(null);

  // Real-time 1-second ticker
  useEffect(() => {
    const id = window.setInterval(() => setNowMillis(Date.now()), 1000);
    return () => window.clearInterval(id);
  }, []);

  // Persist every change locally
  useEffect(() => {
    savePersistedState(state);
  }, [state]);

  // Sync HTML theme classes (Light / Dark / Pure AMOLED Black)
  useEffect(() => {
    const root = document.documentElement;
    if (state.themeMode === 'DARK') {
      root.classList.add('dark');
      root.classList.remove('amoled');
    } else if (state.themeMode === 'AMOLED') {
      root.classList.add('dark', 'amoled');
    } else {
      root.classList.remove('dark', 'amoled');
    }
  }, [state.themeMode]);

  // Transient toast dismissal
  useEffect(() => {
    if (!toast) return;
    const id = window.setTimeout(() => setToast(null), 3200);
    return () => window.clearTimeout(id);
  }, [toast]);

  const showToast = (msg: string) => setToast(msg);

  const todayKey = todayDateKey(nowMillis);
  const todayTaperLogs = useMemo(
    () => state.taperLogs.filter((l) => l.dateKey === todayKey),
    [state.taperLogs, todayKey],
  );

  const stats = useMemo(
    () => computeQuitStats(state.profile, nowMillis, state.slips, todayTaperLogs),
    [state.profile, nowMillis, state.slips, todayTaperLogs],
  );

  const milestones = useMemo(
    () => evaluateMilestones(state.profile.quitTimestampMillis, nowMillis),
    [state.profile.quitTimestampMillis, nowMillis],
  );

  const nextMilestone = useMemo(
    () => getNextMilestone(state.profile.quitTimestampMillis, nowMillis),
    [state.profile.quitTimestampMillis, nowMillis],
  );

  const achievements = useMemo(
    () =>
      evaluateAchievements(
        stats,
        state.cravings,
        state.pledges,
        state.lessonProgress,
        state.unlockedBadgeTimestamps,
      ),
    [stats, state.cravings, state.pledges, state.lessonProgress, state.unlockedBadgeTimestamps],
  );

  const todayPledge = useMemo(
    () => state.pledges.find((p) => p.dateKey === todayKey) ?? null,
    [state.pledges, todayKey],
  );

  const pledgeStreak = useMemo(
    () => computePledgeStreak(state.pledges, nowMillis),
    [state.pledges, nowMillis],
  );

  const spentRewards = useMemo(
    () => state.rewards.filter((r) => r.claimed).reduce((sum, r) => sum + r.cost, 0),
    [state.rewards],
  );
  const availableRewardBudget = Math.max(0, stats.moneySaved - spentRewards);

  const todayChallenge = useMemo(() => getChallengeForDate(nowMillis), [nowMillis]);
  const isTodayChallengeDone = state.completedChallengeDates[todayKey] === todayChallenge.id;

  const navItems: Array<{ id: MainTab; label: string; icon: typeof Home }> = [
    { id: 'home', label: 'Home', icon: Home },
    { id: 'health', label: 'Health', icon: HeartPulse },
    { id: 'journal', label: 'Journal', icon: ClipboardList },
    { id: 'goals', label: 'Goals', icon: Trophy },
    { id: 'learn', label: 'Learn', icon: BookOpen },
  ];

  if (!state.profile.onboardingCompleted || editingProfile) {
    return (
      <div className="amoled-canvas min-h-screen bg-slate-50 dark:bg-slate-950">
        <OnboardingFlow
          initialProfile={state.profile}
          isEditing={editingProfile}
          onCancelEdit={() => setEditingProfile(false)}
          onComplete={(updatedProfile) => {
            setState((prev) => ({ ...prev, profile: updatedProfile }));
            setEditingProfile(false);
            setActiveTab('home');
            showToast('Quit profile saved.');
          }}
        />
      </div>
    );
  }

  return (
    <div className="amoled-canvas flex min-h-screen flex-col bg-slate-50 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      {/* Desktop & Mobile Top Navigation Bar (Strict 3-Zone Contract) */}
      <header className="amoled-surface sticky top-0 z-30 h-14 border-b border-slate-200 bg-white/95 backdrop-blur-md dark:border-slate-800 dark:bg-slate-900/95">
        <div className="mx-auto flex h-full max-w-6xl items-center justify-between gap-8 px-4 sm:px-6">
          {/* Zone 1: Single-line Brand Wordmark */}
          <button
            type="button"
            onClick={() => setActiveTab('home')}
            className="text-lg font-bold tracking-tight text-teal-800 whitespace-nowrap shrink-0 dark:text-teal-400"
          >
            Clearline
          </button>

          {/* Zone 2: 5 Single-Line Navigation Links (Desktop) */}
          <nav aria-label="Primary navigation" className="hidden items-center gap-6 md:flex">
            {navItems.map((item) => {
              const active = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setActiveTab(item.id)}
                  aria-current={active ? 'page' : undefined}
                  className={`py-1 text-sm font-medium transition-colors whitespace-nowrap shrink-0 ${
                    active
                      ? 'text-teal-700 underline decoration-2 underline-offset-8 dark:text-teal-400'
                      : 'text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-100'
                  }`}
                >
                  {item.label}
                </button>
              );
            })}
          </nav>

          {/* Zone 3: Primary Action + Settings */}
          <div className="flex items-center gap-2 shrink-0">
            <button
              type="button"
              onClick={() => setActiveTab('settings')}
              aria-label="Open Settings"
              className={`flex min-h-[40px] min-w-[40px] items-center justify-center rounded-xl transition-colors ${
                activeTab === 'settings'
                  ? 'bg-slate-100 text-teal-700 dark:bg-slate-800 dark:text-teal-400'
                  : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900 dark:text-slate-400 dark:hover:bg-slate-800 dark:hover:text-slate-100'
              }`}
            >
              <Settings className="h-5 w-5" />
            </button>
            <button
              type="button"
              onClick={() => setSosOpen(true)}
              className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-rose-600 px-3.5 py-2 text-xs font-semibold text-white transition-colors hover:bg-rose-700 whitespace-nowrap shrink-0"
            >
              <ShieldAlert className="h-4 w-4" />
              SOS
            </button>
          </div>
        </div>
      </header>

      {/* Main Content Workspace */}
      <main className="mx-auto w-full max-w-6xl flex-1 px-4 pb-24 pt-6 sm:px-6 md:pb-12">
        {activeTab === 'home' && (
          <HomeDashboard
            profile={state.profile}
            stats={stats}
            nextMilestone={nextMilestone}
            todayPledge={todayPledge}
            pledgeStreak={pledgeStreak}
            onCommitPledge={() => {
              setState((prev) => {
                const exists = prev.pledges.some((p) => p.dateKey === todayKey);
                const nextPledges = exists
                  ? prev.pledges.map((p) =>
                      p.dateKey === todayKey
                        ? { ...p, morningCommittedAtMillis: p.morningCommittedAtMillis ?? Date.now() }
                        : p,
                    )
                  : [
                      {
                        dateKey: todayKey,
                        morningCommittedAtMillis: Date.now(),
                        eveningReflection: '',
                        eveningCompletedAtMillis: null,
                      },
                      ...prev.pledges,
                    ];
                return { ...prev, pledges: nextPledges };
              });
              showToast('Daily smoke-free pledge locked in.');
            }}
            onSaveEveningReflection={(reflection) => {
              setState((prev) => ({
                ...prev,
                pledges: prev.pledges.map((p) =>
                  p.dateKey === todayKey
                    ? { ...p, eveningReflection: reflection, eveningCompletedAtMillis: Date.now() }
                    : p,
                ),
              }));
              showToast('Evening reflection saved.');
            }}
            onLogTaperSmoke={() => {
              setState((prev) => ({
                ...prev,
                taperLogs: [
                  {
                    id: `tap_${Date.now()}`,
                    timestampMillis: Date.now(),
                    dateKey: todayKey,
                    units: 1,
                    note: 'Planned taper session',
                  },
                  ...prev.taperLogs,
                ],
              }));
              showToast('Taper session logged — cooldown updated.');
            }}
            onOpenHealth={() => setActiveTab('health')}
            onOpenSos={() => setSosOpen(true)}
          />
        )}

        {activeTab === 'health' && (
          <HealthTimeline
            milestones={milestones}
            onShareMilestone={(headline, subtitle) => setShareCard({ headline, subtitle })}
          />
        )}

        {activeTab === 'journal' && (
          <JournalView
            cravings={state.cravings}
            quitAttempts={state.quitAttempts}
            customTriggers={state.customTriggers}
            currencySymbol={state.profile.currencySymbol}
            onLogCraving={(entry) => {
              setState((prev) => ({
                ...prev,
                cravings: [
                  {
                    id: `cr_${Date.now()}`,
                    timestampMillis: Date.now(),
                    ...entry,
                  },
                  ...prev.cravings,
                ],
              }));
              showToast(
                entry.outcome === 'RESISTED'
                  ? 'Craving defeated and recorded.'
                  : 'Craving logged to your journal.',
              );
            }}
            onDeleteCraving={(id) => {
              setState((prev) => ({
                ...prev,
                cravings: prev.cravings.filter((c) => c.id !== id),
              }));
            }}
            onLogSingleSlip={(units, trigger, reflection) => {
              setState((prev) => ({
                ...prev,
                slips: [
                  {
                    id: `sl_${Date.now()}`,
                    timestampMillis: Date.now(),
                    unitsConsumed: units,
                    trigger,
                    reflection,
                    causedReset: false,
                  },
                  ...prev.slips,
                ],
              }));
              showToast('Single slip logged. Lifetime progress stays intact.');
            }}
            onFullReset={(trigger, reflection) => {
              const now = Date.now();
              setState((prev) => {
                const attemptArchive =
                  !stats.duration.isFuture && stats.duration.totalSeconds > 0
                    ? [
                        {
                          id: `att_${now}`,
                          startTimestampMillis: prev.profile.quitTimestampMillis,
                          endTimestampMillis: now,
                          durationSeconds: stats.duration.totalSeconds,
                          moneySaved: stats.moneySaved,
                          unitsAvoided: stats.unitsAvoided,
                          note: reflection || `Trigger: ${trigger}`,
                        },
                        ...prev.quitAttempts,
                      ]
                    : prev.quitAttempts;
                return {
                  ...prev,
                  profile: { ...prev.profile, quitTimestampMillis: now },
                  quitAttempts: attemptArchive,
                  slips: [
                    {
                      id: `sl_${now}`,
                      timestampMillis: now,
                      unitsConsumed: 1,
                      trigger,
                      reflection,
                      causedReset: true,
                    },
                    ...prev.slips,
                  ],
                };
              });
              showToast('Previous attempt archived to Quit History. Fresh timer started.');
            }}
            onAddCustomTrigger={(label) => {
              setState((prev) => ({
                ...prev,
                customTriggers: prev.customTriggers.includes(label)
                  ? prev.customTriggers
                  : [...prev.customTriggers, label],
              }));
            }}
          />
        )}

        {activeTab === 'goals' && (
          <GoalsView
            currencySymbol={state.profile.currencySymbol}
            stats={stats}
            rewards={state.rewards}
            availableRewardBudget={availableRewardBudget}
            achievements={achievements}
            onAddReward={(title, cost, category) => {
              setState((prev) => ({
                ...prev,
                rewards: [
                  {
                    id: `rew_${Date.now()}`,
                    title,
                    cost,
                    category,
                    createdAtMillis: Date.now(),
                    claimed: false,
                    claimedAtMillis: null,
                  },
                  ...prev.rewards,
                ],
              }));
              showToast(`Added "${title}" to your reward wishlist.`);
            }}
            onToggleClaim={(id) => {
              setState((prev) => ({
                ...prev,
                rewards: prev.rewards.map((r) =>
                  r.id === id
                    ? { ...r, claimed: !r.claimed, claimedAtMillis: !r.claimed ? Date.now() : null }
                    : r,
                ),
              }));
            }}
            onDeleteReward={(id) => {
              setState((prev) => ({
                ...prev,
                rewards: prev.rewards.filter((r) => r.id !== id),
              }));
            }}
            onShareBadge={(headline, subtitle) => setShareCard({ headline, subtitle })}
          />
        )}

        {activeTab === 'learn' && (
          <LearnView
            lessonProgress={state.lessonProgress}
            todayChallenge={todayChallenge}
            isTodayChallengeDone={isTodayChallengeDone}
            onToggleRead={(lessonId) => {
              setState((prev) => {
                const cur = prev.lessonProgress[lessonId] ?? {
                  lessonId,
                  isRead: false,
                  isBookmarked: false,
                };
                return {
                  ...prev,
                  lessonProgress: {
                    ...prev.lessonProgress,
                    [lessonId]: { ...cur, isRead: !cur.isRead },
                  },
                };
              });
            }}
            onToggleBookmark={(lessonId) => {
              setState((prev) => {
                const cur = prev.lessonProgress[lessonId] ?? {
                  lessonId,
                  isRead: false,
                  isBookmarked: false,
                };
                return {
                  ...prev,
                  lessonProgress: {
                    ...prev.lessonProgress,
                    [lessonId]: { ...cur, isBookmarked: !cur.isBookmarked },
                  },
                };
              });
            }}
            onCompleteChallenge={() => {
              setState((prev) => ({
                ...prev,
                completedChallengeDates: {
                  ...prev.completedChallengeDates,
                  [todayKey]: todayChallenge.id,
                },
              }));
              showToast('Daily micro-challenge completed.');
            }}
          />
        )}

        {activeTab === 'settings' && (
          <SettingsView
            state={state}
            onUpdateTheme={(mode) => setState((prev) => ({ ...prev, themeMode: mode }))}
            onUpdateBiometric={(enabled) =>
              setState((prev) => ({ ...prev, biometricLockEnabled: enabled }))
            }
            onUpdateNotifications={(notifications) =>
              setState((prev) => ({ ...prev, notifications }))
            }
            onAddEmergencyContact={(name, phoneNumber, relationship) => {
              setState((prev) => ({
                ...prev,
                emergencyContacts: [
                  ...prev.emergencyContacts,
                  { id: `bud_${Date.now()}`, name, phoneNumber, relationship },
                ],
              }));
              showToast(`Saved ${name} as an accountability buddy.`);
            }}
            onDeleteEmergencyContact={(id) => {
              setState((prev) => ({
                ...prev,
                emergencyContacts: prev.emergencyContacts.filter((c) => c.id !== id),
              }));
            }}
            onEditProfile={() => setEditingProfile(true)}
            onRestoreBackup={(restored) => {
              setState(restored);
              showToast('Backup restored successfully.');
            }}
            onResetAllData={() => {
              clearPersistedState();
              setState(createInitialEmptyState());
              showToast('All local data erased.');
            }}
            onNotify={showToast}
          />
        )}
      </main>

      {/* Mobile Bottom 5-Tab Navigation Bar (h-16; total sticky height 120px <= 15% of 844px) */}
      <nav
        aria-label="Mobile navigation"
        className="amoled-surface fixed bottom-0 left-0 right-0 z-30 h-16 border-t border-slate-200 bg-white/95 backdrop-blur-md dark:border-slate-800 dark:bg-slate-900/95 md:hidden"
      >
        <div className="grid h-full grid-cols-5 items-center">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setActiveTab(item.id)}
                aria-current={active ? 'page' : undefined}
                className={`flex h-full flex-col items-center justify-center gap-1 text-[11px] font-medium transition-colors ${
                  active
                    ? 'text-teal-700 dark:text-teal-400'
                    : 'text-slate-500 dark:text-slate-400'
                }`}
              >
                <Icon className="h-5 w-5" />
                <span>{item.label}</span>
              </button>
            );
          })}
        </div>
      </nav>

      {/* Full-Screen SOS Toolkit Overlay */}
      {sosOpen && (
        <SosToolkit
          profile={state.profile}
          stats={stats}
          emergencyContacts={state.emergencyContacts}
          onClose={() => setSosOpen(false)}
          onDefeatCraving={(toolName) => {
            setState((prev) => ({
              ...prev,
              cravings: [
                {
                  id: `sos_${Date.now()}`,
                  timestampMillis: Date.now(),
                  intensity: 7,
                  triggers: ['SOS Emergency'],
                  mood: 3,
                  copingTool: toolName,
                  note: 'Defeated craving using SOS Toolkit.',
                  outcome: 'RESISTED',
                },
                ...prev.cravings,
              ],
            }));
            showToast('Craving defeated and logged!');
          }}
        />
      )}

      {/* Share Milestone Card Modal */}
      {shareCard && (
        <ShareMilestoneModal
          headline={shareCard.headline}
          subtitle={shareCard.subtitle}
          profile={state.profile}
          stats={stats}
          onClose={() => setShareCard(null)}
        />
      )}

      {/* Subtle Toast Banner */}
      {toast && (
        <div
          role="status"
          aria-live="polite"
          className="fixed bottom-20 left-1/2 z-50 max-w-[90vw] -translate-x-1/2 truncate whitespace-nowrap rounded-xl bg-slate-900 px-4 py-2 text-xs font-medium text-white shadow-lg dark:bg-teal-700 md:bottom-6"
        >
          {toast}
        </div>
      )}
    </div>
  );
}
