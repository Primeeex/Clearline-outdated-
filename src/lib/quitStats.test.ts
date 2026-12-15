import test from 'node:test';
import assert from 'node:assert/strict';
import {
  computeCompoundInvestmentValue,
  computeHourlyRiskHeatmap,
  computePledgeStreak,
  computeQuitStats,
  computeResistanceRate,
  computeTaperAllowance,
  computeTopTriggers,
  decodeBackupJson,
  encodeBackupJson,
  evaluateAchievements,
  evaluateMilestones,
  exportCravingsCsv,
  exportProgressMarkdown,
  todayDateKey,
} from './quitStats';
import { createDeterministicDemoState } from './storage';
import { QuitProfile } from './types';

test('computeQuitStats accurately calculates elapsed time, money saved, avoided units, and 11-min life regained', () => {
  const now = 1_700_000_000_000;
  const tenDaysAgo = now - 10 * 86_400_000;
  const profile: QuitProfile = {
    ...createDeterministicDemoState(now).profile,
    quitMode: 'COLD_TURKEY',
    quitTimestampMillis: tenDaysAgo,
    unitsPerDay: 20,
    unitsPerPack: 20,
    costPerPack: 10,
    minutesPerUnit: 6,
    nicotineMgPerUnit: 1.2,
    tarMgPerUnit: 10,
  };

  const stats = computeQuitStats(profile, now);
  assert.equal(stats.duration.isFuture, false);
  assert.equal(stats.duration.days, 10);
  assert.ok(Math.abs(stats.unitsAvoided - 200) < 0.01);
  assert.ok(Math.abs(stats.moneySaved - 100) < 0.01);
  assert.ok(Math.abs(stats.lifeRegainedMinutes - 2200) < 0.01);
  assert.ok(Math.abs(stats.timeReclaimedMinutes - 1200) < 0.01);
  assert.ok(Math.abs(stats.nicotineAvoidedMg - 240) < 0.01);
  assert.ok(Math.abs(stats.tarAvoidedGrams - 2.0) < 0.01);
});

test('future quit date returns countdown with zero savings', () => {
  const now = 1_700_000_000_000;
  const profile: QuitProfile = {
    ...createDeterministicDemoState(now).profile,
    quitTimestampMillis: now + 4 * 86_400_000,
  };

  const stats = computeQuitStats(profile, now);
  assert.equal(stats.duration.isFuture, true);
  assert.equal(stats.duration.days, 4);
  assert.equal(stats.moneySaved, 0);
  assert.equal(stats.unitsAvoided, 0);
});

test('single slip deducts consumed units without resetting smoke-free duration', () => {
  const now = 1_700_000_000_000;
  const profile: QuitProfile = {
    ...createDeterministicDemoState(now).profile,
    quitTimestampMillis: now - 2 * 86_400_000,
    unitsPerDay: 10,
    unitsPerPack: 20,
    costPerPack: 10,
  };

  const stats = computeQuitStats(profile, now, [
    {
      id: 's1',
      timestampMillis: now - 3_600_000,
      unitsConsumed: 2,
      trigger: 'Stress',
      reflection: 'Deep breath next time',
      causedReset: false,
    },
  ]);

  assert.ok(Math.abs(stats.unitsAvoided - 18) < 0.01);
  assert.ok(Math.abs(stats.moneySaved - 9) < 0.01);
});

test('taper allowance decreases along linear and step-down schedules', () => {
  const start = 1_700_000_000_000;
  const target = start + 28 * 86_400_000;
  const midpoint = start + 14 * 86_400_000;

  const linearProfile: QuitProfile = {
    ...createDeterministicDemoState(start).profile,
    quitMode: 'GRADUAL_TAPER',
    taperStartTimestampMillis: start,
    taperTargetTimestampMillis: target,
    taperStartDailyUnits: 20,
    taperCurve: 'LINEAR',
  };

  assert.equal(computeTaperAllowance(linearProfile, midpoint), 10);
  assert.equal(computeTaperAllowance(linearProfile, target + 1000), 0);

  const stepProfile: QuitProfile = { ...linearProfile, taperCurve: 'STEP_DOWN' };
  assert.equal(computeTaperAllowance(stepProfile, midpoint), 10);
});

test('compound investment simulator outperforms linear savings over 10 years', () => {
  const linear = 10 * 365.25 * 10;
  const invested = computeCompoundInvestmentValue(10, 8, 10);
  assert.ok(invested > linear, `Expected ${invested} > ${linear}`);
});

test('evaluateMilestones clamps all 14 WHO/CDC/ACS milestones between 0 and 1', () => {
  const quit = 1_700_000_000_000;
  const before = evaluateMilestones(quit, quit - 60_000);
  assert.equal(before.length, 14);
  for (const m of before) {
    assert.equal(m.progress, 0);
    assert.equal(m.isUnlocked, false);
  }

  const tenMinLater = evaluateMilestones(quit, quit + 10 * 60_000);
  assert.ok(Math.abs(tenMinLater[0].progress - 0.5) < 0.001);

  const twentyYears = evaluateMilestones(quit, quit + 20 * 365 * 86_400_000);
  for (const m of twentyYears) {
    assert.equal(m.progress, 1);
    assert.equal(m.isUnlocked, true);
  }
});

test('achievements, heatmap, triggers, pledge streak, and lossless JSON backup round-trip work', () => {
  const now = 1_700_000_000_000;
  const demo = createDeterministicDemoState(now);
  const stats = computeQuitStats(demo.profile, now, demo.slips);
  const badges = evaluateAchievements(stats, demo.cravings, demo.pledges, demo.lessonProgress, {});
  assert.ok(badges.length >= 35);
  assert.ok(badges.some((b) => b.isUnlocked));

  const buckets = computeHourlyRiskHeatmap(demo.cravings);
  assert.equal(buckets.length, 24);
  assert.equal(buckets.reduce((a, b) => a + b, 0), demo.cravings.length);

  const topTriggers = computeTopTriggers(demo.cravings);
  assert.ok(topTriggers.length > 0);
  assert.equal(computeResistanceRate(demo.cravings), 1);
  assert.equal(computePledgeStreak(demo.pledges, now), 3);

  const encoded = encodeBackupJson(demo);
  const decoded = decodeBackupJson(encoded);
  assert.equal(decoded.ok, true);
  if (decoded.ok) {
    assert.deepEqual(decoded.data, demo);
  }

  const bad = decodeBackupJson('{broken');
  assert.equal(bad.ok, false);

  const csv = exportCravingsCsv(demo.cravings);
  assert.ok(csv.includes('Timestamp,Intensity,Outcome'));

  const md = exportProgressMarkdown(demo, now);
  assert.ok(md.includes('# Clearline Progress Report'));
  assert.ok(todayDateKey(now).length === 10);
});
