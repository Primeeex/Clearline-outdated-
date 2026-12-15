import { todayDateKey } from './quitStats';
import { ClearlineAppState } from './types';

const STORAGE_KEY = 'clearline_offline_state_v1';

export function createInitialEmptyState(nowMillis: number = Date.now()): ClearlineAppState {
  return {
    schemaVersion: 1,
    profile: {
      onboardingCompleted: false,
      productType: 'CIGARETTES',
      customProductName: '',
      quitMode: 'COLD_TURKEY',
      quitTimestampMillis: nowMillis,
      taperStartTimestampMillis: nowMillis,
      taperTargetTimestampMillis: nowMillis + 30 * 86_400_000,
      taperStartDailyUnits: 16,
      taperCurve: 'LINEAR',
      unitsPerDay: 15,
      unitsPerPack: 20,
      costPerPack: 11.5,
      currencySymbol: '$',
      yearsSmoked: 6,
      nicotineMgPerUnit: 1.2,
      tarMgPerUnit: 10,
      minutesPerUnit: 6,
      motivations: ['Health', 'Money', 'Freedom'],
      personalLetter: 'I am choosing clear lungs, calm mornings, and lasting freedom from nicotine.',
      motivationPhotoDataUrl: null,
    },
    themeMode: 'LIGHT',
    dynamicColor: false,
    biometricLockEnabled: false,
    notifications: {
      milestoneAlertsEnabled: true,
      morningPledgeEnabled: true,
      morningPledgeTime: '08:30',
      eveningReflectionEnabled: true,
      eveningReflectionTime: '21:00',
      highRiskNudgeEnabled: true,
      quietHoursStart: 22,
      quietHoursEnd: 7,
    },
    cravings: [],
    slips: [],
    quitAttempts: [],
    pledges: [],
    rewards: [],
    taperLogs: [],
    emergencyContacts: [],
    lessonProgress: {},
    completedChallengeDates: {},
    customTriggers: [],
    unlockedBadgeTimestamps: {},
  };
}

export function createDeterministicDemoState(nowMillis: number = Date.now()): ClearlineAppState {
  const quitAt = nowMillis - (18 * 86_400_000 + 6 * 3_600_000 + 24 * 60_000);
  const day = 86_400_000;
  const hour = 3_600_000;

  return {
    schemaVersion: 1,
    profile: {
      onboardingCompleted: true,
      productType: 'CIGARETTES',
      customProductName: '',
      quitMode: 'COLD_TURKEY',
      quitTimestampMillis: quitAt,
      taperStartTimestampMillis: quitAt,
      taperTargetTimestampMillis: nowMillis + 14 * day,
      taperStartDailyUnits: 16,
      taperCurve: 'LINEAR',
      unitsPerDay: 16,
      unitsPerPack: 20,
      costPerPack: 12.0,
      currencySymbol: '$',
      yearsSmoked: 7,
      nicotineMgPerUnit: 1.2,
      tarMgPerUnit: 10,
      minutesPerUnit: 6,
      motivations: ['Health', 'Fitness', 'Money', 'Freedom'],
      personalLetter:
        'I want to wake up breathing deeply, run 5K without gasping, and never let a five-minute urge run my schedule again.',
      motivationPhotoDataUrl: null,
    },
    themeMode: 'LIGHT',
    dynamicColor: false,
    biometricLockEnabled: false,
    notifications: {
      milestoneAlertsEnabled: true,
      morningPledgeEnabled: true,
      morningPledgeTime: '08:30',
      eveningReflectionEnabled: true,
      eveningReflectionTime: '21:00',
      highRiskNudgeEnabled: true,
      quietHoursStart: 22,
      quietHoursEnd: 7,
    },
    cravings: [
      {
        id: 'cr_1',
        timestampMillis: nowMillis - 5 * hour,
        intensity: 6,
        triggers: ['Coffee', 'Work'],
        mood: 4,
        copingTool: '4-7-8 Breathing',
        note: 'Switched to cold water first and stepped away from my desk for 3 minutes.',
        outcome: 'RESISTED',
      },
      {
        id: 'cr_2',
        timestampMillis: nowMillis - day - 3 * hour,
        intensity: 8,
        triggers: ['Stress', 'Work'],
        mood: 2,
        copingTool: 'Urge Surfing 5-Min Timer',
        note: 'Tough deadline afternoon — wave peaked at minute 2 and dissolved cleanly.',
        outcome: 'RESISTED',
      },
      {
        id: 'cr_3',
        timestampMillis: nowMillis - 2 * day - 2 * hour,
        intensity: 5,
        triggers: ['After Meal'],
        mood: 4,
        copingTool: 'Cold Water',
        note: 'Brushed teeth right after dinner.',
        outcome: 'RESISTED',
      },
      {
        id: 'cr_4',
        timestampMillis: nowMillis - 3 * day - 6 * hour,
        intensity: 7,
        triggers: ['Social', 'Alcohol'],
        mood: 3,
        copingTool: 'Texted Buddy',
        note: 'Held sparkling water with lime outside with friends.',
        outcome: 'RESISTED',
      },
      {
        id: 'cr_5',
        timestampMillis: nowMillis - 5 * day - 4 * hour,
        intensity: 6,
        triggers: ['Coffee', 'Driving'],
        mood: 3,
        copingTool: 'Zen Bubble Pop',
        note: 'Kept mints in the console and listened to a podcast.',
        outcome: 'RESISTED',
      },
    ],
    slips: [],
    quitAttempts: [
      {
        id: 'att_1',
        startTimestampMillis: nowMillis - 90 * day,
        endTimestampMillis: nowMillis - 79 * day,
        durationSeconds: 11 * 86400,
        moneySaved: 105.6,
        unitsAvoided: 176,
        note: 'Learned that evening social drinks are my primary trigger.',
      },
    ],
    pledges: [
      {
        dateKey: todayDateKey(nowMillis - 3 * day),
        morningCommittedAtMillis: nowMillis - 3 * day,
        eveningReflection: 'Morning coffee swap worked effortlessly.',
        eveningCompletedAtMillis: nowMillis - 3 * day + 12 * hour,
      },
      {
        dateKey: todayDateKey(nowMillis - 2 * day),
        morningCommittedAtMillis: nowMillis - 2 * day,
        eveningReflection: 'Walked 20 minutes after dinner.',
        eveningCompletedAtMillis: nowMillis - 2 * day + 12 * hour,
      },
      {
        dateKey: todayDateKey(nowMillis - day),
        morningCommittedAtMillis: nowMillis - day,
        eveningReflection: 'Surfed an intensity-8 craving without caving.',
        eveningCompletedAtMillis: nowMillis - day + 12 * hour,
      },
    ],
    rewards: [
      {
        id: 'rew_1',
        title: 'Noise-Canceling Headphones',
        cost: 240,
        category: 'Tech',
        createdAtMillis: quitAt,
        claimed: false,
        claimedAtMillis: null,
      },
      {
        id: 'rew_2',
        title: 'Running Shoes Upgrade',
        cost: 135,
        category: 'Fitness',
        createdAtMillis: quitAt,
        claimed: false,
        claimedAtMillis: null,
      },
      {
        id: 'rew_3',
        title: 'Specialty Espresso Beans',
        cost: 32,
        category: 'Treat',
        createdAtMillis: quitAt,
        claimed: true,
        claimedAtMillis: nowMillis - 6 * day,
      },
    ],
    taperLogs: [],
    emergencyContacts: [
      {
        id: 'bud_1',
        name: 'Jordan Rivera',
        phoneNumber: '+1-555-0148',
        relationship: 'Accountability Partner',
      },
    ],
    lessonProgress: {
      cbt_01: { lessonId: 'cbt_01', isRead: true, isBookmarked: true },
      cbt_02: { lessonId: 'cbt_02', isRead: true, isBookmarked: false },
      cbt_04: { lessonId: 'cbt_04', isRead: true, isBookmarked: true },
    },
    completedChallengeDates: {},
    customTriggers: ['Late Night Coding'],
    unlockedBadgeTimestamps: {},
  };
}

export function loadPersistedState(): ClearlineAppState {
  if (typeof window === 'undefined') return createDeterministicDemoState();
  const params = new URLSearchParams(window.location.search);
  const autostart = params.get('autostart') === '1';

  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as ClearlineAppState;
      if (parsed && parsed.profile && typeof parsed.schemaVersion === 'number') {
        if (autostart && !parsed.profile.onboardingCompleted) {
          return createDeterministicDemoState();
        }
        return parsed;
      }
    }
  } catch {
    // Fall back to fresh/demo state if storage is unreadable
  }

  return autostart ? createDeterministicDemoState() : createDeterministicDemoState();
}

export function savePersistedState(state: ClearlineAppState): void {
  if (typeof window === 'undefined') return;
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // Ignore storage quota errors
  }
}

export function clearPersistedState(): void {
  if (typeof window === 'undefined') return;
  try {
    window.localStorage.removeItem(STORAGE_KEY);
  } catch {
    // Ignore
  }
}
