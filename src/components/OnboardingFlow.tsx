import { ChangeEvent, useState } from 'react';
import { ArrowLeft, ArrowRight, Check, ImagePlus } from 'lucide-react';
import { PRODUCT_META, ProductType, QuitMode, QuitProfile, TaperCurve } from '../lib/types';

interface OnboardingFlowProps {
  initialProfile: QuitProfile;
  isEditing?: boolean;
  onComplete: (profile: QuitProfile) => void;
  onCancelEdit?: () => void;
}

const MOTIVATIONS = ['Health', 'Family', 'Money', 'Fitness', 'Freedom', 'Appearance'];
const CURRENCIES = ['$', '€', '£', '¥', '₹', 'C$', 'A$'];

export function OnboardingFlow({
  initialProfile,
  isEditing = false,
  onComplete,
  onCancelEdit,
}: OnboardingFlowProps) {
  const [step, setStep] = useState(0);
  const [productType, setProductType] = useState<ProductType>(initialProfile.productType);
  const [customProductName, setCustomProductName] = useState(initialProfile.customProductName);
  const [quitMode, setQuitMode] = useState<QuitMode>(initialProfile.quitMode);

  const [quitDateStr, setQuitDateStr] = useState(() => {
    const d = new Date(initialProfile.quitTimestampMillis);
    const local = new Date(d.getTime() - d.getTimezoneOffset() * 60_000);
    return local.toISOString().slice(0, 16);
  });

  const [taperStartUnits, setTaperStartUnits] = useState(initialProfile.taperStartDailyUnits);
  const [taperDays, setTaperDays] = useState(30);
  const [taperCurve, setTaperCurve] = useState<TaperCurve>(initialProfile.taperCurve);

  const [unitsPerDay, setUnitsPerDay] = useState(String(initialProfile.unitsPerDay));
  const [unitsPerPack, setUnitsPerPack] = useState(String(initialProfile.unitsPerPack));
  const [costPerPack, setCostPerPack] = useState(String(initialProfile.costPerPack));
  const [currencySymbol, setCurrencySymbol] = useState(initialProfile.currencySymbol);
  const [yearsSmoked, setYearsSmoked] = useState(String(initialProfile.yearsSmoked));
  const [nicotineMg, setNicotineMg] = useState(String(initialProfile.nicotineMgPerUnit));
  const [minutesPerUnit, setMinutesPerUnit] = useState(String(initialProfile.minutesPerUnit));

  const [motivations, setMotivations] = useState<string[]>(initialProfile.motivations);
  const [personalLetter, setPersonalLetter] = useState(initialProfile.personalLetter);
  const [photoDataUrl, setPhotoDataUrl] = useState<string | null>(initialProfile.motivationPhotoDataUrl);

  const toggleMotivation = (m: string) => {
    setMotivations((prev) => (prev.includes(m) ? prev.filter((item) => item !== m) : [...prev, m]));
  };

  const handlePhotoUpload = (e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        setPhotoDataUrl(reader.result);
      }
    };
    reader.readAsDataURL(file);
  };

  const handleFinish = () => {
    const now = Date.now();
    const parsedQuit = Date.parse(quitDateStr);
    const chosenQuitTs = Number.isNaN(parsedQuit) ? now : parsedQuit;

    onComplete({
      onboardingCompleted: true,
      productType,
      customProductName: customProductName.trim(),
      quitMode,
      quitTimestampMillis: quitMode === 'GRADUAL_TAPER' ? now + taperDays * 86_400_000 : chosenQuitTs,
      taperStartTimestampMillis: now,
      taperTargetTimestampMillis: now + taperDays * 86_400_000,
      taperStartDailyUnits: Math.max(1, taperStartUnits),
      taperCurve,
      unitsPerDay: Math.max(1, Number(unitsPerDay) || 15),
      unitsPerPack: Math.max(1, Math.round(Number(unitsPerPack) || 20)),
      costPerPack: Math.max(0, Number(costPerPack) || 10.5),
      currencySymbol,
      yearsSmoked: Math.max(0, Math.round(Number(yearsSmoked) || 5)),
      nicotineMgPerUnit: Math.max(0, Number(nicotineMg) || 1.2),
      tarMgPerUnit: productType === 'VAPING' ? 0 : 10,
      minutesPerUnit: Math.max(0.5, Number(minutesPerUnit) || 6),
      motivations: motivations.length > 0 ? motivations : ['Health'],
      personalLetter: personalLetter.trim() || 'I choose clean air, calm focus, and freedom.',
      motivationPhotoDataUrl: photoDataUrl,
    });
  };

  const activeProduct = PRODUCT_META[productType];

  return (
    <div className="mx-auto max-w-2xl px-4 py-8 sm:px-6">
      <div className="amoled-surface rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900 sm:p-8">
        <div className="mb-6 flex items-center justify-between gap-4">
          <div>
            <p className="text-xs font-medium text-teal-700 dark:text-teal-400">
              Step {step + 1} of 4 · Stored strictly on-device
            </p>
            <h1 className="mt-1 text-2xl font-bold tracking-tight text-slate-900 dark:text-slate-100">
              {isEditing ? 'Edit Quit Profile' : 'Set up Clearline'}
            </h1>
          </div>
          {isEditing && onCancelEdit && (
            <button
              type="button"
              onClick={onCancelEdit}
              className="min-h-[44px] rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800"
            >
              Cancel
            </button>
          )}
        </div>

        <div className="mb-8 h-1.5 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
          <div
            className="h-full rounded-full bg-teal-700 transition-all duration-200 dark:bg-teal-400"
            style={{ width: `${((step + 1) / 4) * 100}%` }}
          />
        </div>

        {step === 0 && (
          <div className="space-y-4">
            <h2 className="text-lg font-semibold text-slate-900 dark:text-slate-100">
              1. What product are you quitting?
            </h2>
            <div className="grid gap-3 sm:grid-cols-2">
              {(Object.keys(PRODUCT_META) as ProductType[]).map((type) => {
                const meta = PRODUCT_META[type];
                const selected = productType === type;
                return (
                  <button
                    key={type}
                    type="button"
                    onClick={() => setProductType(type)}
                    className={`min-h-[72px] rounded-xl border p-4 text-left transition-colors ${
                      selected
                        ? 'border-teal-700 bg-teal-50/70 dark:border-teal-400 dark:bg-teal-950/40'
                        : 'border-slate-200 bg-white hover:bg-slate-50 dark:border-slate-800 dark:bg-slate-900 dark:hover:bg-slate-800/60'
                    }`}
                  >
                    <div className="font-semibold text-slate-900 dark:text-slate-100">{meta.displayName}</div>
                    <div className="mt-1 text-xs text-slate-500 dark:text-slate-400">
                      Tracked by {meta.unitPlural} per {meta.containerLabel.toLowerCase()}
                    </div>
                  </button>
                );
              })}
            </div>
            {productType === 'CUSTOM' && (
              <div>
                <label htmlFor="custom-product-name" className="block text-sm font-medium text-slate-700 dark:text-slate-300">
                  Custom product name
                </label>
                <input
                  id="custom-product-name"
                  type="text"
                  value={customProductName}
                  onChange={(e) => setCustomProductName(e.target.value)}
                  placeholder="e.g. Nicotine pouches"
                  className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-900 focus:border-teal-700 focus:outline-none dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100"
                />
              </div>
            )}
          </div>
        )}

        {step === 1 && (
          <div className="space-y-5">
            <h2 className="text-lg font-semibold text-slate-900 dark:text-slate-100">
              2. Choose your quit strategy
            </h2>
            <div className="grid grid-cols-2 gap-3 rounded-xl bg-slate-100 p-1.5 dark:bg-slate-800">
              <button
                type="button"
                onClick={() => setQuitMode('COLD_TURKEY')}
                className={`min-h-[44px] rounded-lg px-3 text-sm font-semibold transition-colors ${
                  quitMode === 'COLD_TURKEY'
                    ? 'bg-white text-slate-900 shadow-sm dark:bg-slate-900 dark:text-slate-100'
                    : 'text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-100'
                }`}
              >
                Cold Turkey
              </button>
              <button
                type="button"
                onClick={() => setQuitMode('GRADUAL_TAPER')}
                className={`min-h-[44px] rounded-lg px-3 text-sm font-semibold transition-colors ${
                  quitMode === 'GRADUAL_TAPER'
                    ? 'bg-white text-slate-900 shadow-sm dark:bg-slate-900 dark:text-slate-100'
                    : 'text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-100'
                }`}
              >
                Gradual Taper
              </button>
            </div>

            {quitMode === 'COLD_TURKEY' ? (
              <div className="space-y-4">
                <p className="text-sm text-slate-600 dark:text-slate-400">
                  Pick your exact quit date and time — past, right now, or a future preparation date.
                </p>
                <div className="flex flex-wrap gap-2">
                  {[
                    { label: 'Quit Right Now', offsetDays: 0 },
                    { label: '7 Days Ago', offsetDays: -7 },
                    { label: 'In 3 Days (Prep)', offsetDays: 3 },
                  ].map((preset) => (
                    <button
                      key={preset.label}
                      type="button"
                      onClick={() => {
                        const d = new Date(Date.now() + preset.offsetDays * 86_400_000);
                        const local = new Date(d.getTime() - d.getTimezoneOffset() * 60_000);
                        setQuitDateStr(local.toISOString().slice(0, 16));
                      }}
                      className="min-h-[40px] rounded-lg border border-slate-200 px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800"
                    >
                      {preset.label}
                    </button>
                  ))}
                </div>
                <div>
                  <label htmlFor="quit-datetime" className="block text-sm font-medium text-slate-700 dark:text-slate-300">
                    Quit date and time
                  </label>
                  <input
                    id="quit-datetime"
                    type="datetime-local"
                    value={quitDateStr}
                    onChange={(e) => setQuitDateStr(e.target.value)}
                    className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-900 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100"
                  />
                </div>
              </div>
            ) : (
              <div className="space-y-4">
                <div>
                  <label htmlFor="taper-units" className="flex justify-between text-sm font-medium text-slate-700 dark:text-slate-300">
                    <span>Starting daily {activeProduct.unitPlural}</span>
                    <span className="font-mono-tabular font-semibold text-teal-700 dark:text-teal-400">{taperStartUnits}</span>
                  </label>
                  <input
                    id="taper-units"
                    type="range"
                    min={2}
                    max={60}
                    value={taperStartUnits}
                    onChange={(e) => setTaperStartUnits(Number(e.target.value))}
                    className="mt-2 w-full accent-teal-700"
                  />
                </div>
                <div>
                  <label htmlFor="taper-days" className="flex justify-between text-sm font-medium text-slate-700 dark:text-slate-300">
                    <span>Days to reach zero</span>
                    <span className="font-mono-tabular font-semibold text-teal-700 dark:text-teal-400">{taperDays} days</span>
                  </label>
                  <input
                    id="taper-days"
                    type="range"
                    min={7}
                    max={90}
                    value={taperDays}
                    onChange={(e) => setTaperDays(Number(e.target.value))}
                    className="mt-2 w-full accent-teal-700"
                  />
                </div>
                <div className="grid grid-cols-2 gap-3">
                  {(['LINEAR', 'STEP_DOWN'] as TaperCurve[]).map((curve) => (
                    <button
                      key={curve}
                      type="button"
                      onClick={() => setTaperCurve(curve)}
                      className={`min-h-[44px] rounded-xl border px-3 py-2 text-sm font-medium transition-colors ${
                        taperCurve === curve
                          ? 'border-teal-700 bg-teal-50 text-teal-900 dark:border-teal-400 dark:bg-teal-950/40 dark:text-teal-200'
                          : 'border-slate-200 text-slate-700 dark:border-slate-700 dark:text-slate-300'
                      }`}
                    >
                      {curve === 'LINEAR' ? 'Linear Daily Reduction' : 'Weekly Step-Down'}
                    </button>
                  ))}
                </div>
              </div>
            )}
          </div>
        )}

        {step === 2 && (
          <div className="space-y-4">
            <h2 className="text-lg font-semibold text-slate-900 dark:text-slate-100">
              3. Usage and financial baseline
            </h2>
            <div>
              <span className="block text-sm font-medium text-slate-700 dark:text-slate-300">Currency</span>
              <div className="mt-2 flex flex-wrap gap-2">
                {CURRENCIES.map((sym) => (
                  <button
                    key={sym}
                    type="button"
                    onClick={() => setCurrencySymbol(sym)}
                    className={`min-h-[40px] min-w-[44px] rounded-lg border px-3 text-sm font-semibold transition-colors ${
                      currencySymbol === sym
                        ? 'border-teal-700 bg-teal-700 text-white'
                        : 'border-slate-200 text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800'
                    }`}
                  >
                    {sym}
                  </button>
                ))}
              </div>
            </div>
            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label htmlFor="units-day" className="block text-sm font-medium text-slate-700 dark:text-slate-300">
                  {activeProduct.unitPlural} per day
                </label>
                <input
                  id="units-day"
                  type="number"
                  min={1}
                  value={unitsPerDay}
                  onChange={(e) => setUnitsPerDay(e.target.value)}
                  className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm font-mono-tabular dark:border-slate-700 dark:bg-slate-950"
                />
              </div>
              <div>
                <label htmlFor="units-pack" className="block text-sm font-medium text-slate-700 dark:text-slate-300">
                  Units per {activeProduct.containerLabel}
                </label>
                <input
                  id="units-pack"
                  type="number"
                  min={1}
                  value={unitsPerPack}
                  onChange={(e) => setUnitsPerPack(e.target.value)}
                  className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm font-mono-tabular dark:border-slate-700 dark:bg-slate-950"
                />
              </div>
              <div>
                <label htmlFor="cost-pack" className="block text-sm font-medium text-slate-700 dark:text-slate-300">
                  Cost per {activeProduct.containerLabel} ({currencySymbol})
                </label>
                <input
                  id="cost-pack"
                  type="number"
                  step="0.1"
                  min={0}
                  value={costPerPack}
                  onChange={(e) => setCostPerPack(e.target.value)}
                  className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm font-mono-tabular dark:border-slate-700 dark:bg-slate-950"
                />
              </div>
              <div>
                <label htmlFor="years-smoked" className="block text-sm font-medium text-slate-700 dark:text-slate-300">
                  Years used
                </label>
                <input
                  id="years-smoked"
                  type="number"
                  min={0}
                  value={yearsSmoked}
                  onChange={(e) => setYearsSmoked(e.target.value)}
                  className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm font-mono-tabular dark:border-slate-700 dark:bg-slate-950"
                />
              </div>
              <div>
                <label htmlFor="nicotine-mg" className="block text-sm font-medium text-slate-700 dark:text-slate-300">
                  Nicotine mg per unit
                </label>
                <input
                  id="nicotine-mg"
                  type="number"
                  step="0.1"
                  min={0}
                  value={nicotineMg}
                  onChange={(e) => setNicotineMg(e.target.value)}
                  className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm font-mono-tabular dark:border-slate-700 dark:bg-slate-950"
                />
              </div>
              <div>
                <label htmlFor="minutes-unit" className="block text-sm font-medium text-slate-700 dark:text-slate-300">
                  Avg minutes per session
                </label>
                <input
                  id="minutes-unit"
                  type="number"
                  step="0.5"
                  min={0.5}
                  value={minutesPerUnit}
                  onChange={(e) => setMinutesPerUnit(e.target.value)}
                  className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm font-mono-tabular dark:border-slate-700 dark:bg-slate-950"
                />
              </div>
            </div>
          </div>
        )}

        {step === 3 && (
          <div className="space-y-5">
            <h2 className="text-lg font-semibold text-slate-900 dark:text-slate-100">
              4. Your personal &ldquo;Why I Quit&rdquo;
            </h2>
            <div className="flex flex-wrap gap-2">
              {MOTIVATIONS.map((m) => {
                const active = motivations.includes(m);
                return (
                  <button
                    key={m}
                    type="button"
                    onClick={() => toggleMotivation(m)}
                    className={`min-h-[42px] rounded-xl border px-4 text-sm font-medium transition-colors ${
                      active
                        ? 'border-teal-700 bg-teal-700 text-white'
                        : 'border-slate-200 text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800'
                    }`}
                  >
                    {m}
                  </button>
                );
              })}
            </div>
            <div>
              <label htmlFor="personal-letter" className="block text-sm font-medium text-slate-700 dark:text-slate-300">
                Letter or mantra to your future self
              </label>
              <textarea
                id="personal-letter"
                rows={4}
                value={personalLetter}
                onChange={(e) => setPersonalLetter(e.target.value)}
                className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-900 focus:border-teal-700 focus:outline-none dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100"
              />
            </div>
            <div>
              <label className="inline-flex min-h-[44px] cursor-pointer items-center gap-2 rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800">
                <ImagePlus className="h-4 w-4" />
                <span>{photoDataUrl ? 'Change Motivation Photo' : 'Attach Local Motivation Photo'}</span>
                <input type="file" accept="image/*" onChange={handlePhotoUpload} className="sr-only" />
              </label>
              {photoDataUrl && (
                <div className="mt-3 flex items-center gap-3">
                  <img
                    src={photoDataUrl}
                    alt="Personal motivation"
                    className="h-16 w-16 rounded-xl object-cover border border-slate-200 dark:border-slate-700"
                  />
                  <button
                    type="button"
                    onClick={() => setPhotoDataUrl(null)}
                    className="text-xs font-medium text-rose-600 hover:underline"
                  >
                    Remove photo
                  </button>
                </div>
              )}
            </div>
          </div>
        )}

        <div className="mt-8 flex items-center justify-between border-t border-slate-100 pt-5 dark:border-slate-800">
          {step > 0 ? (
            <button
              type="button"
              onClick={() => setStep((s) => s - 1)}
              className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800"
            >
              <ArrowLeft className="h-4 w-4" />
              Back
            </button>
          ) : (
            <div />
          )}

          {step < 3 ? (
            <button
              type="button"
              onClick={() => setStep((s) => s + 1)}
              className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-teal-700 px-5 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-teal-800"
            >
              Continue
              <ArrowRight className="h-4 w-4" />
            </button>
          ) : (
            <button
              type="button"
              onClick={handleFinish}
              className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-teal-700 px-5 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-teal-800"
            >
              <Check className="h-4 w-4" />
              {isEditing ? 'Save Quit Profile' : 'Start Clearline'}
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
