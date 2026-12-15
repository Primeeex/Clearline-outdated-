import { ChangeEvent, FormEvent, useState } from 'react';
import { Download, ExternalLink, FileCode2, Shield, Trash2, Upload, X } from 'lucide-react';
import {
  decodeBackupJson,
  encodeBackupJson,
  exportCravingsCsv,
  exportProgressMarkdown,
} from '../lib/quitStats';
import { ClearlineAppState, NotificationSettings, ThemeMode } from '../lib/types';

interface SettingsViewProps {
  state: ClearlineAppState;
  onUpdateTheme: (mode: ThemeMode) => void;
  onUpdateBiometric: (enabled: boolean) => void;
  onUpdateNotifications: (settings: NotificationSettings) => void;
  onAddEmergencyContact: (name: string, phone: string, relationship: string) => void;
  onDeleteEmergencyContact: (id: string) => void;
  onEditProfile: () => void;
  onRestoreBackup: (restored: ClearlineAppState) => void;
  onResetAllData: () => void;
  onNotify: (msg: string) => void;
}

export function SettingsView({
  state,
  onUpdateTheme,
  onUpdateBiometric,
  onUpdateNotifications,
  onAddEmergencyContact,
  onDeleteEmergencyContact,
  onEditProfile,
  onRestoreBackup,
  onResetAllData,
  onNotify,
}: SettingsViewProps) {
  const [buddyName, setBuddyName] = useState('');
  const [buddyPhone, setBuddyPhone] = useState('');
  const [buddyRelation, setBuddyRelation] = useState('Friend');
  const [showLicense, setShowLicense] = useState(false);
  const [resetStep, setResetStep] = useState<0 | 1 | 2>(0);

  const downloadFile = (content: string, filename: string, mime: string) => {
    const blob = new Blob([content], { type: mime });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(url);
  };

  const handleImportJson = (e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        const result = decodeBackupJson(reader.result);
        if (result.ok) {
          onRestoreBackup(result.data);
        } else {
          onNotify(`Could not restore backup: ${result.error}`);
        }
      }
    };
    reader.readAsText(file);
    e.target.value = '';
  };

  const handleAddBuddy = (e: FormEvent) => {
    e.preventDefault();
    if (!buddyName.trim() || !buddyPhone.trim()) return;
    onAddEmergencyContact(buddyName.trim(), buddyPhone.trim(), buddyRelation.trim() || 'Friend');
    setBuddyName('');
    setBuddyPhone('');
    setBuddyRelation('Friend');
  };

  const n = state.notifications;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-slate-900 dark:text-slate-100">
          Settings, Data Portability & Open-Source About
        </h1>
        <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
          100% offline-first storage. Export, restore, or erase your local records at any time.
        </p>
      </div>

      <div className="grid gap-6 lg:grid-cols-2">
        {/* Theme & Privacy */}
        <section className="amoled-surface space-y-5 rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <div>
            <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">Appearance</h2>
            <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
              Switch between Light, Dark, and Pure AMOLED Black surfaces.
            </p>
            <div className="mt-3 grid grid-cols-3 gap-2">
              {(
                [
                  { id: 'LIGHT' as ThemeMode, label: 'Light' },
                  { id: 'DARK' as ThemeMode, label: 'Dark' },
                  { id: 'AMOLED' as ThemeMode, label: 'AMOLED Black' },
                ] as const
              ).map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => onUpdateTheme(item.id)}
                  className={`min-h-[44px] rounded-xl border px-3 text-xs font-semibold transition-colors ${
                    state.themeMode === item.id
                      ? 'border-teal-700 bg-teal-700 text-white'
                      : 'border-slate-200 text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800'
                  }`}
                >
                  {item.label}
                </button>
              ))}
            </div>
          </div>

          <div className="border-t border-slate-100 pt-4 dark:border-slate-800">
            <div className="flex items-center justify-between gap-4">
              <div>
                <p className="text-sm font-semibold text-slate-900 dark:text-slate-100">
                  Biometric / PIN App Lock (Android)
                </p>
                <p className="text-xs text-slate-500 dark:text-slate-400">
                  Requires device authentication on app resume via androidx.biometric.
                </p>
              </div>
              <input
                type="checkbox"
                aria-label="Enable biometric app lock"
                checked={state.biometricLockEnabled}
                onChange={(e) => onUpdateBiometric(e.target.checked)}
                className="h-5 w-5 accent-teal-700"
              />
            </div>

            <button
              type="button"
              onClick={onEditProfile}
              className="mt-4 min-h-[44px] w-full rounded-xl border border-slate-200 px-4 py-2 text-sm font-semibold text-slate-800 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
            >
              Edit Quit Profile & Strategy
            </button>
          </div>
        </section>

        {/* Smart Notifications */}
        <section className="amoled-surface space-y-4 rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <div>
            <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
              Smart Notification Schedule
            </h2>
            <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
              Quiet Hours: {n.quietHoursStart}:00 – {n.quietHoursEnd}:00 · Powered by AndroidX WorkManager.
            </p>
          </div>

          <div className="space-y-3 text-sm">
            <label className="flex min-h-[40px] items-center justify-between gap-3">
              <span>Health & time milestone alerts</span>
              <input
                type="checkbox"
                checked={n.milestoneAlertsEnabled}
                onChange={(e) => onUpdateNotifications({ ...n, milestoneAlertsEnabled: e.target.checked })}
                className="h-5 w-5 accent-teal-700"
              />
            </label>
            <label className="flex min-h-[40px] items-center justify-between gap-3">
              <span>Morning pledge reminder ({n.morningPledgeTime})</span>
              <input
                type="checkbox"
                checked={n.morningPledgeEnabled}
                onChange={(e) => onUpdateNotifications({ ...n, morningPledgeEnabled: e.target.checked })}
                className="h-5 w-5 accent-teal-700"
              />
            </label>
            <label className="flex min-h-[40px] items-center justify-between gap-3">
              <span>Evening reflection check-in ({n.eveningReflectionTime})</span>
              <input
                type="checkbox"
                checked={n.eveningReflectionEnabled}
                onChange={(e) => onUpdateNotifications({ ...n, eveningReflectionEnabled: e.target.checked })}
                className="h-5 w-5 accent-teal-700"
              />
            </label>
            <label className="flex min-h-[40px] items-center justify-between gap-3">
              <span>Smart peak craving hour nudge</span>
              <input
                type="checkbox"
                checked={n.highRiskNudgeEnabled}
                onChange={(e) => onUpdateNotifications({ ...n, highRiskNudgeEnabled: e.target.checked })}
                className="h-5 w-5 accent-teal-700"
              />
            </label>
          </div>
        </section>

        {/* Emergency Accountability Contacts */}
        <section className="amoled-surface space-y-4 rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
            Emergency Accountability Buddies
          </h2>

          <form onSubmit={handleAddBuddy} className="grid gap-2.5 sm:grid-cols-3">
            <input
              type="text"
              value={buddyName}
              onChange={(e) => setBuddyName(e.target.value)}
              placeholder="Name"
              aria-label="Buddy name"
              className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-950"
            />
            <input
              type="tel"
              value={buddyPhone}
              onChange={(e) => setBuddyPhone(e.target.value)}
              placeholder="Phone"
              aria-label="Buddy phone number"
              className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-950"
            />
            <button
              type="submit"
              className="min-h-[42px] rounded-xl bg-teal-700 px-4 text-sm font-semibold text-white hover:bg-teal-800"
            >
              Add Buddy
            </button>
          </form>

          {state.emergencyContacts.length > 0 && (
            <ul className="divide-y divide-slate-100 text-sm dark:divide-slate-800">
              {state.emergencyContacts.map((c) => (
                <li key={c.id} className="flex items-center justify-between py-2.5">
                  <div>
                    <p className="font-medium text-slate-900 dark:text-slate-100">{c.name}</p>
                    <p className="text-xs text-slate-500 dark:text-slate-400">
                      {c.relationship} · {c.phoneNumber}
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => onDeleteEmergencyContact(c.id)}
                    aria-label={`Remove buddy ${c.name}`}
                    className="flex h-10 w-10 items-center justify-center rounded-lg text-slate-400 hover:bg-slate-100 hover:text-rose-600 dark:hover:bg-slate-800"
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>

        {/* Backup & Export */}
        <section className="amoled-surface space-y-4 rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
            Backup, Restore & Export
          </h2>
          <div className="grid gap-3 sm:grid-cols-2">
            <button
              type="button"
              onClick={() => {
                downloadFile(encodeBackupJson(state), 'clearline_backup.json', 'application/json');
                onNotify('Exported full JSON backup.');
              }}
              className="inline-flex min-h-[44px] items-center justify-center gap-2 rounded-xl bg-teal-700 px-4 text-sm font-semibold text-white hover:bg-teal-800"
            >
              <Download className="h-4 w-4" />
              Export JSON Backup
            </button>

            <label className="inline-flex min-h-[44px] cursor-pointer items-center justify-center gap-2 rounded-xl border border-slate-200 px-4 text-sm font-semibold text-slate-800 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800">
              <Upload className="h-4 w-4" />
              Restore JSON
              <input type="file" accept="application/json" onChange={handleImportJson} className="sr-only" />
            </label>

            <button
              type="button"
              onClick={() => {
                downloadFile(exportCravingsCsv(state.cravings), 'clearline_cravings.csv', 'text/csv');
                onNotify('Exported cravings CSV.');
              }}
              className="min-h-[44px] rounded-xl border border-slate-200 px-4 text-sm font-medium text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800"
            >
              Export Cravings (.CSV)
            </button>

            <button
              type="button"
              onClick={() => {
                downloadFile(exportProgressMarkdown(state, Date.now()), 'clearline_report.md', 'text/markdown');
                onNotify('Exported Markdown progress report.');
              }}
              className="min-h-[44px] rounded-xl border border-slate-200 px-4 text-sm font-medium text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800"
            >
              Export Report (.MD)
            </button>
          </div>

          <div className="border-t border-slate-100 pt-3 dark:border-slate-800">
            <button
              type="button"
              onClick={() => setResetStep(1)}
              className="min-h-[44px] text-sm font-semibold text-rose-600 hover:underline dark:text-rose-400"
            >
              Reset All Local Data
            </button>
          </div>
        </section>
      </div>

      {/* Android Studio Package & Auto-Release CI/CD Summary */}
      <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
        <div className="flex items-start gap-3">
          <FileCode2 className="mt-0.5 h-5 w-5 shrink-0 text-teal-700 dark:text-teal-400" />
          <div className="space-y-2">
            <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
              Native Android Repository & Automated APK Releases
            </h2>
            <p className="text-sm leading-relaxed text-slate-600 dark:text-slate-400">
              This repository contains the complete Kotlin 2.1 + Jetpack Compose + Material 3 + Room KSP + Jetpack
              Glance Android Studio Gradle project configured under package{' '}
              <code className="font-mono-tabular text-xs text-teal-700 dark:text-teal-400">me.preonic.clearline</code>,
              paired with <code className="font-mono-tabular text-xs">.github/workflows/release.yml</code> which
              automatically runs unit tests, bumps and pushes SemVer Git tags, builds release &amp; debug APKs with
              SHA-256 checksums, and publishes downloadable APKs to GitHub Releases on every push to{' '}
              <code className="font-mono-tabular text-xs">main</code>.
            </p>
            <p className="font-mono-tabular text-xs text-slate-500 dark:text-slate-400">
              Build locally: ./gradlew assembleDebug · Run tests: ./gradlew testDebugUnitTest
            </p>
          </div>
        </div>
      </section>

      {/* Open-Source About */}
      <section className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
        <div className="flex items-center gap-2 text-teal-700 dark:text-teal-400">
          <Shield className="h-5 w-5" />
          <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
            About Clearline · Open Source (MIT)
          </h2>
        </div>
        <p className="mt-2 text-sm leading-relaxed text-slate-600 dark:text-slate-400">
          Privacy Pledge: 100% offline-first, zero analytics, zero telemetry, zero ads, and no external servers. Built
          for lasting smoke-free clarity.
        </p>
        <div className="mt-4 flex flex-wrap gap-3">
          <a
            href="https://github.com/Primeeex/Clearline"
            target="_blank"
            rel="noreferrer"
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-slate-200 px-4 text-sm font-medium text-slate-800 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
          >
            github.com/Primeeex/Clearline
            <ExternalLink className="h-3.5 w-3.5" />
          </a>
          <a
            href="https://github.com/Primeeex/Clearline/issues"
            target="_blank"
            rel="noreferrer"
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-slate-200 px-4 text-sm font-medium text-slate-800 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
          >
            Report an Issue
            <ExternalLink className="h-3.5 w-3.5" />
          </a>
          <button
            type="button"
            onClick={() => setShowLicense(true)}
            className="min-h-[44px] rounded-xl border border-slate-200 px-4 text-sm font-medium text-slate-800 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
          >
            View MIT License
          </button>
        </div>
      </section>

      {/* MIT License Dialog */}
      {showLicense && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 p-4 backdrop-blur-sm"
          role="dialog"
          aria-modal="true"
          aria-label="MIT License"
        >
          <div className="amoled-surface w-full max-w-lg rounded-2xl border border-slate-200 bg-white p-6 shadow-xl dark:border-slate-800 dark:bg-slate-900">
            <div className="flex items-center justify-between">
              <h3 className="text-lg font-semibold">MIT License</h3>
              <button
                type="button"
                onClick={() => setShowLicense(false)}
                aria-label="Close license dialog"
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            <p className="mt-3 text-sm leading-relaxed text-slate-600 dark:text-slate-300">
              Copyright (c) 2026 Primeeex (https://github.com/Primeeex). Permission is hereby granted, free of charge,
              to any person obtaining a copy of this software and associated documentation files to deal in the
              Software without restriction, including without limitation the rights to use, copy, modify, merge,
              publish, distribute, sublicense, and/or sell copies of the Software.
            </p>
            <div className="mt-5 flex justify-end">
              <button
                type="button"
                onClick={() => setShowLicense(false)}
                className="min-h-[44px] rounded-xl bg-teal-700 px-5 text-sm font-semibold text-white"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Double-Confirm Reset Dialog */}
      {resetStep > 0 && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 p-4 backdrop-blur-sm"
          role="dialog"
          aria-modal="true"
          aria-label="Confirm Data Reset"
        >
          <div className="amoled-surface w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-xl dark:border-slate-800 dark:bg-slate-900">
            <h3 className="text-lg font-semibold text-slate-900 dark:text-slate-100">
              {resetStep === 1 ? 'Erase All Local Data?' : 'Final Confirmation'}
            </h3>
            <p className="mt-2 text-sm text-slate-600 dark:text-slate-400">
              {resetStep === 1
                ? 'This clears your quit profile, cravings, pledges, rewards, and history on this device. Export a JSON backup first if needed.'
                : 'Are you absolutely sure? This action cannot be undone.'}
            </p>
            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setResetStep(0)}
                className="min-h-[44px] rounded-xl border border-slate-200 px-4 text-sm font-medium dark:border-slate-700"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  if (resetStep === 1) {
                    setResetStep(2);
                  } else {
                    onResetAllData();
                    setResetStep(0);
                  }
                }}
                className="min-h-[44px] rounded-xl bg-rose-600 px-5 text-sm font-semibold text-white hover:bg-rose-700"
              >
                {resetStep === 1 ? 'Continue' : 'Erase Everything'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
