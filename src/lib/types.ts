export type ProductType = 'CIGARETTES' | 'VAPING' | 'HEATED_TOBACCO' | 'CUSTOM';
export type QuitMode = 'COLD_TURKEY' | 'GRADUAL_TAPER';
export type TaperCurve = 'LINEAR' | 'STEP_DOWN';
export type ThemeMode = 'LIGHT' | 'DARK' | 'AMOLED';
export type CravingOutcome = 'RESISTED' | 'SLIPPED';
export type MainTab = 'home' | 'health' | 'journal' | 'goals' | 'learn' | 'settings';

export type AchievementCategory =
  | 'TIME_SMOKE_FREE'
  | 'MONEY_SAVED'
  | 'UNITS_AVOIDED'
  | 'CRAVINGS_DEFEATED'
  | 'DAILY_PLEDGES'
  | 'MINDFULNESS';

export interface ProductMeta {
  id: ProductType;
  displayName: string;
  unitSingular: string;
  unitPlural: string;
  containerLabel: string;
}

export const PRODUCT_META: Record<ProductType, ProductMeta> = {
  CIGARETTES: {
    id: 'CIGARETTES',
    displayName: 'Cigarettes',
    unitSingular: 'cigarette',
    unitPlural: 'cigarettes',
    containerLabel: 'Pack',
  },
  VAPING: {
    id: 'VAPING',
    displayName: 'Vaping / E-Cigarettes',
    unitSingular: 'puff',
    unitPlural: 'puffs',
    containerLabel: 'Pod / Bottle',
  },
  HEATED_TOBACCO: {
    id: 'HEATED_TOBACCO',
    displayName: 'Heated Tobacco',
    unitSingular: 'stick',
    unitPlural: 'sticks',
    containerLabel: 'Pack',
  },
  CUSTOM: {
    id: 'CUSTOM',
    displayName: 'Custom Product',
    unitSingular: 'unit',
    unitPlural: 'units',
    containerLabel: 'Pack',
  },
};

export interface QuitProfile {
  onboardingCompleted: boolean;
  productType: ProductType;
  customProductName: string;
  quitMode: QuitMode;
  quitTimestampMillis: number;
  taperStartTimestampMillis: number;
  taperTargetTimestampMillis: number;
  taperStartDailyUnits: number;
  taperCurve: TaperCurve;
  unitsPerDay: number;
  unitsPerPack: number;
  costPerPack: number;
  currencySymbol: string;
  yearsSmoked: number;
  nicotineMgPerUnit: number;
  tarMgPerUnit: number;
  minutesPerUnit: number;
  motivations: string[];
  personalLetter: string;
  motivationPhotoDataUrl: string | null;
}

export interface NotificationSettings {
  milestoneAlertsEnabled: boolean;
  morningPledgeEnabled: boolean;
  morningPledgeTime: string;
  eveningReflectionEnabled: boolean;
  eveningReflectionTime: string;
  highRiskNudgeEnabled: boolean;
  quietHoursStart: number;
  quietHoursEnd: number;
}

export interface CravingRecord {
  id: string;
  timestampMillis: number;
  intensity: number;
  triggers: string[];
  mood: number;
  copingTool: string;
  note: string;
  outcome: CravingOutcome;
}

export interface SlipRecord {
  id: string;
  timestampMillis: number;
  unitsConsumed: number;
  trigger: string;
  reflection: string;
  causedReset: boolean;
}

export interface QuitAttemptRecord {
  id: string;
  startTimestampMillis: number;
  endTimestampMillis: number;
  durationSeconds: number;
  moneySaved: number;
  unitsAvoided: number;
  note: string;
}

export interface DailyPledgeRecord {
  dateKey: string;
  morningCommittedAtMillis: number | null;
  eveningReflection: string;
  eveningCompletedAtMillis: number | null;
}

export interface RewardGoalRecord {
  id: string;
  title: string;
  cost: number;
  category: string;
  createdAtMillis: number;
  claimed: boolean;
  claimedAtMillis: number | null;
}

export interface TaperLogRecord {
  id: string;
  timestampMillis: number;
  dateKey: string;
  units: number;
  note: string;
}

export interface EmergencyContactRecord {
  id: string;
  name: string;
  phoneNumber: string;
  relationship: string;
}

export interface LessonProgressRecord {
  lessonId: string;
  isRead: boolean;
  isBookmarked: boolean;
}

export interface ClearlineAppState {
  schemaVersion: number;
  profile: QuitProfile;
  themeMode: ThemeMode;
  dynamicColor: boolean;
  biometricLockEnabled: boolean;
  notifications: NotificationSettings;
  cravings: CravingRecord[];
  slips: SlipRecord[];
  quitAttempts: QuitAttemptRecord[];
  pledges: DailyPledgeRecord[];
  rewards: RewardGoalRecord[];
  taperLogs: TaperLogRecord[];
  emergencyContacts: EmergencyContactRecord[];
  lessonProgress: Record<string, LessonProgressRecord>;
  completedChallengeDates: Record<string, string>;
  customTriggers: string[];
  unlockedBadgeTimestamps: Record<string, number>;
}

export interface DurationBreakdown {
  isFuture: boolean;
  totalSeconds: number;
  years: number;
  months: number;
  days: number;
  hours: number;
  minutes: number;
  seconds: number;
}

export interface QuitStats {
  duration: DurationBreakdown;
  unitsAvoided: number;
  moneySaved: number;
  lifeRegainedMinutes: number;
  timeReclaimedMinutes: number;
  nicotineAvoidedMg: number;
  tarAvoidedGrams: number;
  dailySavingsRate: number;
  taperAllowanceToday: number;
  taperSmokedToday: number;
  taperCooldownMinutes: number;
}

export interface HealthMilestone {
  id: string;
  title: string;
  timeframeLabel: string;
  durationSeconds: number;
  summary: string;
  scienceNote: string;
  sourceCitation: string;
}

export interface MilestoneStatus {
  milestone: HealthMilestone;
  progress: number;
  isUnlocked: boolean;
  unlockTimestampMillis: number;
  remainingSeconds: number;
}

export interface AchievementDefinition {
  id: string;
  title: string;
  description: string;
  category: AchievementCategory;
  targetValue: number;
}

export interface AchievementProgress {
  definition: AchievementDefinition;
  currentValue: number;
  progress: number;
  isUnlocked: boolean;
  unlockedAtMillis: number | null;
}

export interface CbtLesson {
  id: string;
  title: string;
  category: string;
  readTimeMinutes: number;
  summary: string;
  body: string;
  actionTip: string;
}

export interface MicroChallenge {
  id: string;
  title: string;
  description: string;
  category: string;
}
