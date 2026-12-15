import { ACHIEVEMENT_DEFINITIONS, HEALTH_MILESTONES } from './cbtData';
import {
  AchievementProgress,
  ClearlineAppState,
  CravingRecord,
  DailyPledgeRecord,
  DurationBreakdown,
  LessonProgressRecord,
  MilestoneStatus,
  PRODUCT_META,
  QuitProfile,
  QuitStats,
  SlipRecord,
  TaperLogRecord,
} from './types';

const SECONDS_PER_MINUTE = 60;
const SECONDS_PER_HOUR = 3600;
const SECONDS_PER_DAY = 86400;
const DAYS_PER_MONTH = 30.4375;
const DAYS_PER_YEAR = 365.25;
export const LIFE_MINUTES_PER_UNIT = 11;

export function todayDateKey(nowMillis: number = Date.now()): string {
  const d = new Date(nowMillis);
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

export function breakDownSeconds(totalSeconds: number, isFuture: boolean): DurationBreakdown {
  const safeTotal = Math.max(0, Math.floor(totalSeconds));
  const totalDays = Math.floor(safeTotal / SECONDS_PER_DAY);
  const years = Math.floor(totalDays / DAYS_PER_YEAR);
  const remAfterYears = totalDays - Math.floor(years * DAYS_PER_YEAR);
  const months = Math.floor(remAfterYears / DAYS_PER_MONTH);
  const days = Math.max(0, remAfterYears - Math.floor(months * DAYS_PER_MONTH));
  const remSeconds = safeTotal % SECONDS_PER_DAY;
  const hours = Math.floor(remSeconds / SECONDS_PER_HOUR);
  const minutes = Math.floor((remSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE);
  const seconds = remSeconds % SECONDS_PER_MINUTE;

  return { isFuture, totalSeconds: safeTotal, years, months, days, hours, minutes, seconds };
}

export function computeTaperAllowance(profile: QuitProfile, nowMillis: number): number {
  if (profile.quitMode !== 'GRADUAL_TAPER') return 0;
  const startUnits = Math.max(0, Math.floor(profile.taperStartDailyUnits));
  if (startUnits === 0) return 0;
  if (nowMillis >= profile.taperTargetTimestampMillis) return 0;

  const totalSpan = Math.max(86_400_000, profile.taperTargetTimestampMillis - profile.taperStartTimestampMillis);
  const elapsed = Math.min(totalSpan, Math.max(0, nowMillis - profile.taperStartTimestampMillis));
  const progress = elapsed / totalSpan;

  if (profile.taperCurve === 'LINEAR') {
    return Math.min(startUnits, Math.max(0, Math.ceil(startUnits * (1 - progress))));
  }

  const totalWeeks = Math.max(1, Math.ceil(totalSpan / (7 * 86_400_000)));
  const currentWeek = Math.min(totalWeeks, Math.max(0, Math.floor(elapsed / (7 * 86_400_000))));
  const stepFraction = currentWeek / totalWeeks;
  return Math.min(startUnits, Math.max(0, Math.ceil(startUnits * (1 - stepFraction))));
}

export function computeTaperCooldownMinutes(
  allowanceToday: number,
  taperLogsToday: TaperLogRecord[],
  nowMillis: number,
): number {
  if (allowanceToday <= 0 || taperLogsToday.length === 0) return 0;
  const wakingMinutes = 16 * 60;
  const spacingMinutes = Math.max(15, Math.round(wakingMinutes / allowanceToday));
  const latest = taperLogsToday.reduce((acc, log) => (log.timestampMillis > acc ? log.timestampMillis : acc), 0);
  const elapsedMinutes = Math.floor((nowMillis - latest) / 60_000);
  return Math.max(0, spacingMinutes - elapsedMinutes);
}

export function computeQuitStats(
  profile: QuitProfile,
  nowMillis: number,
  slips: SlipRecord[] = [],
  taperLogsToday: TaperLogRecord[] = [],
): QuitStats {
  const diffMillis = nowMillis - profile.quitTimestampMillis;
  const isFuture = diffMillis < 0;
  const absSeconds = Math.floor(Math.abs(diffMillis) / 1000);
  const duration = breakDownSeconds(absSeconds, isFuture);

  const safePackSize = Math.max(1, profile.unitsPerPack);
  const safeUnitsPerDay = Math.max(0, profile.unitsPerDay);
  const safeCostPerPack = Math.max(0, profile.costPerPack);
  const costPerUnit = safeCostPerPack / safePackSize;
  const dailySavingsRate = safeUnitsPerDay * costPerUnit;

  const elapsedDays = isFuture ? 0 : absSeconds / SECONDS_PER_DAY;
  const slipUnitsAfterQuit = slips
    .filter((s) => !s.causedReset && s.timestampMillis >= profile.quitTimestampMillis)
    .reduce((sum, s) => sum + Math.max(0, s.unitsConsumed), 0);

  const taperSmokedToday = taperLogsToday.reduce((sum, l) => sum + Math.max(0, l.units), 0);
  const taperAllowanceToday = computeTaperAllowance(profile, nowMillis);
  const taperCooldownMinutes = computeTaperCooldownMinutes(taperAllowanceToday, taperLogsToday, nowMillis);

  const rawUnitsAvoided =
    profile.quitMode === 'GRADUAL_TAPER'
      ? Math.max(
          0,
          Math.max(0, (nowMillis - profile.taperStartTimestampMillis) / 86_400_000) *
            Math.max(0, profile.taperStartDailyUnits) -
            slipUnitsAfterQuit -
            taperSmokedToday,
        )
      : Math.max(0, elapsedDays * safeUnitsPerDay - slipUnitsAfterQuit);

  return {
    duration,
    unitsAvoided: rawUnitsAvoided,
    moneySaved: rawUnitsAvoided * costPerUnit,
    lifeRegainedMinutes: rawUnitsAvoided * LIFE_MINUTES_PER_UNIT,
    timeReclaimedMinutes: rawUnitsAvoided * Math.max(0, profile.minutesPerUnit),
    nicotineAvoidedMg: rawUnitsAvoided * Math.max(0, profile.nicotineMgPerUnit),
    tarAvoidedGrams: (rawUnitsAvoided * Math.max(0, profile.tarMgPerUnit)) / 1000,
    dailySavingsRate,
    taperAllowanceToday,
    taperSmokedToday,
    taperCooldownMinutes,
  };
}

export function computeCompoundInvestmentValue(
  dailySavingsRate: number,
  annualReturnPercent: number,
  years: number,
): number {
  if (dailySavingsRate <= 0 || years <= 0) return 0;
  const monthlyContribution = dailySavingsRate * (DAYS_PER_YEAR / 12);
  const months = years * 12;
  const monthlyRate = annualReturnPercent / 100 / 12;
  if (monthlyRate <= 0) return monthlyContribution * months;
  return monthlyContribution * ((Math.pow(1 + monthlyRate, months) - 1) / monthlyRate);
}

export function evaluateMilestones(quitTimestampMillis: number, nowMillis: number): MilestoneStatus[] {
  const elapsedSeconds = Math.max(0, Math.floor((nowMillis - quitTimestampMillis) / 1000));
  return HEALTH_MILESTONES.map((milestone) => {
    const rawProgress = milestone.durationSeconds <= 0 ? 1 : elapsedSeconds / milestone.durationSeconds;
    const progress = Math.min(1, Math.max(0, rawProgress));
    const isUnlocked = elapsedSeconds >= milestone.durationSeconds;
    const unlockTimestampMillis = quitTimestampMillis + milestone.durationSeconds * 1000;
    const remainingSeconds = Math.max(0, milestone.durationSeconds - elapsedSeconds);
    return { milestone, progress, isUnlocked, unlockTimestampMillis, remainingSeconds };
  });
}

export function getNextMilestone(quitTimestampMillis: number, nowMillis: number): MilestoneStatus {
  const list = evaluateMilestones(quitTimestampMillis, nowMillis);
  return list.find((item) => !item.isUnlocked) ?? list[list.length - 1];
}

export function evaluateAchievements(
  stats: QuitStats,
  cravings: CravingRecord[],
  pledges: DailyPledgeRecord[],
  lessonProgress: Record<string, LessonProgressRecord>,
  unlockedTimestamps: Record<string, number>,
): AchievementProgress[] {
  const elapsedSeconds = stats.duration.isFuture ? 0 : stats.duration.totalSeconds;
  const resistedCount = cravings.filter((c) => c.outcome === 'RESISTED').length;
  const pledgeCount = pledges.filter((p) => p.morningCommittedAtMillis !== null).length;
  const readCount = Object.values(lessonProgress).filter((l) => l.isRead).length;

  return ACHIEVEMENT_DEFINITIONS.map((def) => {
    let currentValue = 0;
    switch (def.category) {
      case 'TIME_SMOKE_FREE':
        currentValue = elapsedSeconds;
        break;
      case 'MONEY_SAVED':
        currentValue = stats.moneySaved;
        break;
      case 'UNITS_AVOIDED':
        currentValue = stats.unitsAvoided;
        break;
      case 'CRAVINGS_DEFEATED':
        currentValue = resistedCount;
        break;
      case 'DAILY_PLEDGES':
        currentValue = pledgeCount;
        break;
      case 'MINDFULNESS':
        currentValue = readCount;
        break;
    }
    const progress = def.targetValue <= 0 ? 1 : Math.min(1, Math.max(0, currentValue / def.targetValue));
    const storedTs = unlockedTimestamps[def.id] ?? null;
    const isUnlocked = storedTs !== null || currentValue >= def.targetValue;
    return { definition: def, currentValue, progress, isUnlocked, unlockedAtMillis: storedTs };
  });
}

export function computeHourlyRiskHeatmap(cravings: CravingRecord[]): number[] {
  const buckets = new Array<number>(24).fill(0);
  for (const entry of cravings) {
    const hour = new Date(entry.timestampMillis).getHours();
    if (hour >= 0 && hour < 24) {
      buckets[hour] += 1;
    }
  }
  return buckets;
}

export function computePeakRiskHour(cravings: CravingRecord[]): number | null {
  if (cravings.length === 0) return null;
  const buckets = computeHourlyRiskHeatmap(cravings);
  const maxVal = Math.max(...buckets);
  if (maxVal === 0) return null;
  return buckets.findIndex((v) => v === maxVal);
}

export function computeTopTriggers(cravings: CravingRecord[]): Array<{ trigger: string; count: number }> {
  const counts = new Map<string, number>();
  for (const entry of cravings) {
    for (const trig of entry.triggers) {
      const clean = trig.trim();
      if (clean) counts.set(clean, (counts.get(clean) ?? 0) + 1);
    }
  }
  return Array.from(counts.entries())
    .map(([trigger, count]) => ({ trigger, count }))
    .sort((a, b) => b.count - a.count);
}

export function computeResistanceRate(cravings: CravingRecord[]): number {
  if (cravings.length === 0) return 1;
  const resisted = cravings.filter((c) => c.outcome === 'RESISTED').length;
  return resisted / cravings.length;
}

export function computePledgeStreak(pledges: DailyPledgeRecord[], nowMillis: number): number {
  const committed = new Set(pledges.filter((p) => p.morningCommittedAtMillis !== null).map((p) => p.dateKey));
  let streak = 0;
  let cursor = new Date(nowMillis);
  while (true) {
    const key = todayDateKey(cursor.getTime());
    if (committed.has(key)) {
      streak += 1;
      cursor = new Date(cursor.getTime() - 86_400_000);
    } else if (streak === 0) {
      cursor = new Date(cursor.getTime() - 86_400_000);
      const yKey = todayDateKey(cursor.getTime());
      if (committed.has(yKey)) {
        streak += 1;
        cursor = new Date(cursor.getTime() - 86_400_000);
      } else {
        break;
      }
    } else {
      break;
    }
  }
  return streak;
}

export function triggerCounterStrategy(trigger: string): string {
  switch (trigger.toLowerCase()) {
    case 'stress':
      return 'Take 3 cycles of 4-7-8 breathing; stress drops faster without nicotine\'s heart-rate spike.';
    case 'coffee':
      return 'Switch mugs, drink a tall glass of cold water first, or move to a different chair during coffee.';
    case 'alcohol':
      return 'Alternate every drink with sparkling water and step outside only with non-smoking friends.';
    case 'after meal':
      return 'Brush your teeth, chew mint gum, or take a brisk 5-minute walk immediately after eating.';
    case 'social':
      return 'Keep your hands occupied with a cold glass or mint and say "No thanks, I don\'t smoke."';
    case 'boredom':
      return 'Open Zen Bubble Pop or Pattern Memory for 2 minutes until the dopamine wave crests.';
    case 'driving':
      return 'Keep cinnamon toothpicks or mints in the center console and play an engaging podcast.';
    case 'waking up':
      return 'Drink 300ml of water immediately upon waking and commit to your Clearline Daily Pledge.';
    case 'work':
      return 'Take a 3-minute stretch break away from your desk rather than stepping out to smoke.';
    default:
      return 'Delay 5 minutes, take slow breaths, drink cold water, and shift your physical environment.';
  }
}

export function formatDurationCompact(minutes: number): string {
  const total = Math.max(0, Math.floor(minutes));
  const days = Math.floor(total / (60 * 24));
  const hours = Math.floor((total % (60 * 24)) / 60);
  const mins = total % 60;
  if (days > 0) return `${days}d ${hours}h`;
  if (hours > 0) return `${hours}h ${mins}m`;
  return `${mins}m`;
}

export function encodeBackupJson(state: ClearlineAppState): string {
  return JSON.stringify(state, null, 2);
}

export function decodeBackupJson(raw: string): { ok: true; data: ClearlineAppState } | { ok: false; error: string } {
  try {
    const parsed = JSON.parse(raw) as Partial<ClearlineAppState>;
    if (!parsed || typeof parsed !== 'object' || typeof parsed.schemaVersion !== 'number' || !parsed.profile) {
      return { ok: false, error: 'Missing required Clearline backup fields.' };
    }
    if (!Array.isArray(parsed.cravings) || !Array.isArray(parsed.rewards)) {
      return { ok: false, error: 'Backup structure is incomplete or corrupted.' };
    }
    return { ok: true, data: parsed as ClearlineAppState };
  } catch (err) {
    return { ok: false, error: err instanceof Error ? err.message : 'Invalid JSON syntax.' };
  }
}

export function exportCravingsCsv(cravings: CravingRecord[]): string {
  const escape = (val: string) => `"${val.replace(/"/g, '""')}"`;
  const header = 'Timestamp,Intensity,Outcome,Mood,Triggers,CopingTool,Note';
  const rows = cravings.map((c) => {
    const iso = new Date(c.timestampMillis).toISOString();
    return [
      iso,
      c.intensity,
      c.outcome,
      c.mood,
      escape(c.triggers.join('; ')),
      escape(c.copingTool),
      escape(c.note),
    ].join(',');
  });
  return [header, ...rows].join('\n');
}

export function exportProgressMarkdown(state: ClearlineAppState, nowMillis: number): string {
  const stats = computeQuitStats(state.profile, nowMillis, state.slips);
  const product = PRODUCT_META[state.profile.productType];
  const resistancePct = Math.round(computeResistanceRate(state.cravings) * 100);
  const topTriggers = computeTopTriggers(state.cravings).slice(0, 5);

  const lines = [
    '# Clearline Progress Report',
    '',
    `- **Product:** ${product.displayName}`,
    `- **Quit Mode:** ${state.profile.quitMode === 'COLD_TURKEY' ? 'Cold Turkey' : 'Gradual Taper'}`,
    `- **Smoke-Free Duration:** ${stats.duration.years}y ${stats.duration.months}m ${stats.duration.days}d ${stats.duration.hours}h ${stats.duration.minutes}m`,
    `- **Money Saved:** ${state.profile.currencySymbol}${stats.moneySaved.toFixed(2)}`,
    `- **Units Avoided:** ${Math.floor(stats.unitsAvoided)} ${product.unitPlural}`,
    `- **Life Regained (est.):** ${formatDurationCompact(stats.lifeRegainedMinutes)}`,
    `- **Cravings Logged:** ${state.cravings.length} (${resistancePct}% resisted)`,
    `- **Daily Pledges Completed:** ${state.pledges.filter((p) => p.morningCommittedAtMillis !== null).length}`,
    '',
  ];

  if (topTriggers.length > 0) {
    lines.push('## Top Craving Triggers');
    for (const item of topTriggers) {
      lines.push(`- **${item.trigger}** (${item.count}) — ${triggerCounterStrategy(item.trigger)}`);
    }
    lines.push('');
  }

  lines.push('## Personal Why');
  lines.push(`> ${state.profile.personalLetter}`);
  return lines.join('\n');
}
