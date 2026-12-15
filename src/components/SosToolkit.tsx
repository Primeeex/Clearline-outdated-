import { MouseEvent, useEffect, useRef, useState } from 'react';
import { ArrowLeft, CheckCircle2, MessageSquare, Phone, Play, Pause, RotateCcw } from 'lucide-react';
import { EmergencyContactRecord, PRODUCT_META, QuitProfile, QuitStats } from '../lib/types';

interface SosToolkitProps {
  profile: QuitProfile;
  stats: QuitStats;
  emergencyContacts: EmergencyContactRecord[];
  onClose: () => void;
  onDefeatCraving: (toolName: string) => void;
}

type SosToolId = 'urge' | 'breathe' | 'games' | 'why' | 'grounding' | 'buddy';
type BreathModeId = '478' | 'box' | 'resonant';

const BREATH_MODES: Record<
  BreathModeId,
  { label: string; inhale: number; hold1: number; exhale: number; hold2: number }
> = {
  '478': { label: '4-7-8 Relaxing', inhale: 4, hold1: 7, exhale: 8, hold2: 0 },
  box: { label: '4-4-4-4 Box', inhale: 4, hold1: 4, exhale: 4, hold2: 4 },
  resonant: { label: '5.5s Resonant', inhale: 5.5, hold1: 0, exhale: 5.5, hold2: 0 },
};

const GROUNDING_STEPS = [
  '5 things you can SEE around you right now',
  '4 things you can physically TOUCH',
  '3 distinct sounds you can HEAR',
  '2 scents you can SMELL (or clean air)',
  '1 calming truth or thing you can TASTE',
];

export function SosToolkit({
  profile,
  stats,
  emergencyContacts,
  onClose,
  onDefeatCraving,
}: SosToolkitProps) {
  const [activeTool, setActiveTool] = useState<SosToolId>('urge');

  const tabs: Array<{ id: SosToolId; label: string }> = [
    { id: 'urge', label: 'Urge Surf' },
    { id: 'breathe', label: 'Breathe' },
    { id: 'games', label: 'Mini-Games' },
    { id: 'why', label: 'My Why' },
    { id: 'grounding', label: '5-4-3-2-1' },
    { id: 'buddy', label: 'Buddy' },
  ];

  return (
    <div
      className="fixed inset-0 z-50 flex flex-col overflow-y-auto bg-slate-950 text-slate-100"
      role="dialog"
      aria-modal="true"
      aria-label="SOS Craving Emergency Toolkit"
    >
      <header className="sticky top-0 z-10 border-b border-slate-800 bg-slate-950/95 backdrop-blur-md">
        <div className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-4 py-3.5 sm:px-6">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={onClose}
              aria-label="Exit SOS Toolkit"
              className="inline-flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-slate-800 text-slate-300 transition-colors hover:bg-slate-900 hover:text-white"
            >
              <ArrowLeft className="h-5 w-5" />
            </button>
            <div>
              <h1 className="text-base font-bold text-white sm:text-lg">SOS Calm Mode</h1>
              <p className="text-xs text-slate-400">Pause here. Every craving passes in 3 to 5 minutes.</p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => {
              onDefeatCraving(tabs.find((t) => t.id === activeTool)?.label ?? 'SOS Toolkit');
              onClose();
            }}
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-emerald-600 px-4 py-2 text-sm font-semibold text-white transition-colors hover:bg-emerald-500 whitespace-nowrap"
          >
            <CheckCircle2 className="h-4 w-4" />
            I Beat the Craving!
          </button>
        </div>

        <nav aria-label="SOS tools" className="mx-auto flex max-w-5xl gap-2 overflow-x-auto px-4 pb-3 sm:px-6">
          {tabs.map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setActiveTool(tab.id)}
              className={`min-h-[40px] shrink-0 rounded-xl px-4 text-sm font-medium transition-colors whitespace-nowrap ${
                activeTool === tab.id
                  ? 'bg-teal-700 text-white'
                  : 'bg-slate-900 text-slate-300 hover:bg-slate-800 hover:text-white'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </nav>
      </header>

      <main className="mx-auto w-full max-w-4xl flex-1 px-4 py-6 sm:px-6">
        {activeTool === 'urge' && <UrgeSurfPanel />}
        {activeTool === 'breathe' && <GuidedBreathingPanel />}
        {activeTool === 'games' && <MiniGamesPanel />}
        {activeTool === 'why' && <PersonalWhyPanel profile={profile} stats={stats} />}
        {activeTool === 'grounding' && <GroundingPanel />}
        {activeTool === 'buddy' && <BuddyPanel contacts={emergencyContacts} />}
      </main>
    </div>
  );
}

function UrgeSurfPanel() {
  const [secondsLeft, setSecondsLeft] = useState(300);
  const [running, setRunning] = useState(true);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const phaseRef = useRef(0);
  const secondsRef = useRef(secondsLeft);
  secondsRef.current = secondsLeft;

  useEffect(() => {
    if (!running) return;
    const timer = window.setInterval(() => {
      setSecondsLeft((prev) => (prev > 0 ? prev - 1 : 0));
    }, 1000);
    return () => window.clearInterval(timer);
  }, [running]);

  useEffect(() => {
    let rafId = 0;
    const draw = () => {
      const canvas = canvasRef.current;
      if (canvas) {
        const ctx = canvas.getContext('2d');
        if (ctx) {
          const w = canvas.width;
          const h = canvas.height;
          ctx.clearRect(0, 0, w, h);

          const elapsed = (300 - secondsRef.current) / 300;
          const envelope = Math.max(0.18, Math.sin(elapsed * Math.PI));
          const midY = h * 0.56;
          const amp = h * 0.32 * envelope;

          if (running) phaseRef.current += 0.05;

          ctx.lineWidth = 4;
          ctx.strokeStyle = '#2DD4BF';
          ctx.beginPath();
          for (let x = 0; x <= w; x += 6) {
            const y = midY + Math.sin((x / w) * Math.PI * 4 + phaseRef.current) * amp;
            if (x === 0) ctx.moveTo(x, y);
            else ctx.lineTo(x, y);
          }
          ctx.stroke();

          ctx.lineWidth = 2;
          ctx.strokeStyle = 'rgba(16, 185, 129, 0.55)';
          ctx.beginPath();
          for (let x = 0; x <= w; x += 6) {
            const y = midY + Math.sin((x / w) * Math.PI * 3 - phaseRef.current * 0.7) * (amp * 0.6);
            if (x === 0) ctx.moveTo(x, y);
            else ctx.lineTo(x, y);
          }
          ctx.stroke();
        }
      }
      rafId = window.requestAnimationFrame(draw);
    };
    rafId = window.requestAnimationFrame(draw);
    return () => window.cancelAnimationFrame(rafId);
  }, [running]);

  const mins = String(Math.floor(secondsLeft / 60)).padStart(2, '0');
  const secs = String(secondsLeft % 60).padStart(2, '0');

  return (
    <div className="space-y-6 rounded-2xl border border-slate-800 bg-slate-900 p-6 sm:p-8">
      <div>
        <h2 className="text-xl font-bold text-white">Urge Surfing 5-Minute Wave</h2>
        <p className="mt-1 text-sm text-slate-400">
          Observe the craving rise, crest, and dissolve without acting on it. Most urges peak around 90 seconds and
          fade within 3 to 5 minutes.
        </p>
      </div>

      <div className="overflow-hidden rounded-xl border border-slate-800 bg-slate-950 p-4">
        <canvas
          ref={canvasRef}
          width={720}
          height={180}
          data-testid="urge-wave-canvas"
          className="h-44 w-full block"
        />
      </div>

      <div className="flex flex-col items-center gap-4">
        <div className="font-mono-tabular text-5xl font-bold text-white">
          {mins}:{secs}
        </div>
        <div className="flex flex-wrap items-center justify-center gap-3">
          <button
            type="button"
            onClick={() => setRunning((r) => !r)}
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-slate-700 px-5 py-2 text-sm font-medium text-slate-200 hover:bg-slate-800"
          >
            {running ? <Pause className="h-4 w-4" /> : <Play className="h-4 w-4" />}
            {running ? 'Pause' : 'Resume'}
          </button>
          <button
            type="button"
            onClick={() => {
              setSecondsLeft(300);
              setRunning(true);
            }}
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-slate-700 px-5 py-2 text-sm font-medium text-slate-200 hover:bg-slate-800"
          >
            <RotateCcw className="h-4 w-4" />
            Reset 5:00
          </button>
        </div>
      </div>
    </div>
  );
}

function GuidedBreathingPanel() {
  const [mode, setMode] = useState<BreathModeId>('478');
  const [running, setRunning] = useState(true);
  const [phaseLabel, setPhaseLabel] = useState('Inhale');
  const [cycles, setCycles] = useState(0);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const elapsedRef = useRef(0);
  const lastPhaseRef = useRef('Inhale');

  useEffect(() => {
    elapsedRef.current = 0;
    setCycles(0);
    setPhaseLabel('Inhale');
  }, [mode]);

  useEffect(() => {
    let rafId = 0;
    let lastTs = performance.now();
    const cfg = BREATH_MODES[mode];
    const total = cfg.inhale + cfg.hold1 + cfg.exhale + cfg.hold2;

    const tick = (now: number) => {
      const dt = Math.min(0.1, (now - lastTs) / 1000);
      lastTs = now;
      if (running) {
        elapsedRef.current += dt;
      }

      const pos = elapsedRef.current % total;
      let scale = 0.45;
      let label = 'Inhale';
      if (pos < cfg.inhale) {
        label = 'Inhale';
        scale = 0.45 + 0.55 * (pos / cfg.inhale);
      } else if (pos < cfg.inhale + cfg.hold1) {
        label = 'Hold';
        scale = 1.0;
      } else if (pos < cfg.inhale + cfg.hold1 + cfg.exhale) {
        label = 'Exhale';
        const exPos = pos - cfg.inhale - cfg.hold1;
        scale = 1.0 - 0.55 * (exPos / cfg.exhale);
      } else {
        label = 'Hold Empty';
        scale = 0.45;
      }

      if (label !== lastPhaseRef.current) {
        lastPhaseRef.current = label;
        setPhaseLabel(label);
        setCycles(Math.floor(elapsedRef.current / total));
      }

      const canvas = canvasRef.current;
      if (canvas) {
        const ctx = canvas.getContext('2d');
        if (ctx) {
          const w = canvas.width;
          const h = canvas.height;
          ctx.clearRect(0, 0, w, h);
          const cx = w / 2;
          const cy = h / 2;
          const maxR = Math.min(w, h) * 0.42;

          ctx.fillStyle = 'rgba(45, 212, 191, 0.16)';
          ctx.beginPath();
          ctx.arc(cx, cy, maxR * scale * 1.12, 0, Math.PI * 2);
          ctx.fill();

          ctx.fillStyle = '#0F766E';
          ctx.beginPath();
          ctx.arc(cx, cy, maxR * scale, 0, Math.PI * 2);
          ctx.fill();

          ctx.strokeStyle = '#2DD4BF';
          ctx.lineWidth = 3;
          ctx.stroke();
        }
      }
      rafId = window.requestAnimationFrame(tick);
    };

    rafId = window.requestAnimationFrame(tick);
    return () => window.cancelAnimationFrame(rafId);
  }, [mode, running]);

  return (
    <div className="space-y-6 rounded-2xl border border-slate-800 bg-slate-900 p-6 sm:p-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-xl font-bold text-white">Guided Breathing Studio</h2>
          <p className="mt-1 text-sm text-slate-400">Slow rhythmic exhales activate parasympathetic calm.</p>
        </div>
        <div className="flex flex-wrap gap-2">
          {(Object.keys(BREATH_MODES) as BreathModeId[]).map((id) => (
            <button
              key={id}
              type="button"
              onClick={() => setMode(id)}
              className={`min-h-[40px] rounded-xl px-3.5 text-xs font-semibold transition-colors ${
                mode === id ? 'bg-teal-700 text-white' : 'bg-slate-800 text-slate-300 hover:bg-slate-700'
              }`}
            >
              {BREATH_MODES[id].label}
            </button>
          ))}
        </div>
      </div>

      <div className="relative flex flex-col items-center justify-center py-4">
        <div className="relative flex items-center justify-center">
          <canvas ref={canvasRef} width={280} height={280} data-testid="breathing-orb-canvas" className="h-64 w-64" />
          <span className="pointer-events-none absolute text-xl font-bold text-white">{phaseLabel}</span>
        </div>
        <p className="mt-3 font-mono-tabular text-sm text-slate-300">Completed cycles: {cycles}</p>
        <button
          type="button"
          onClick={() => setRunning((r) => !r)}
          className="mt-4 min-h-[44px] rounded-xl border border-slate-700 px-5 py-2 text-sm font-medium text-slate-200 hover:bg-slate-800"
        >
          {running ? 'Pause Breathing' : 'Resume Breathing'}
        </button>
      </div>
    </div>
  );
}

function MiniGamesPanel() {
  const [game, setGame] = useState<'bubbles' | 'memory' | 'reflex'>('bubbles');
  return (
    <div className="space-y-5 rounded-2xl border border-slate-800 bg-slate-900 p-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold text-white">Hand-Busy Distraction Mini-Games</h2>
          <p className="mt-1 text-sm text-slate-400">Occupy working memory and hands for 2 minutes while the urge fades.</p>
        </div>
        <div className="flex gap-2">
          {[
            { id: 'bubbles' as const, label: 'Zen Bubble Pop' },
            { id: 'memory' as const, label: 'Pattern Memory' },
            { id: 'reflex' as const, label: 'Quick Tap Reflex' },
          ].map((item) => (
            <button
              key={item.id}
              type="button"
              onClick={() => setGame(item.id)}
              className={`min-h-[40px] rounded-xl px-3.5 text-xs font-semibold ${
                game === item.id ? 'bg-teal-700 text-white' : 'bg-slate-800 text-slate-300 hover:bg-slate-700'
              }`}
            >
              {item.label}
            </button>
          ))}
        </div>
      </div>

      {game === 'bubbles' && <ZenBubbleGame />}
      {game === 'memory' && <PatternMemoryGame />}
      {game === 'reflex' && <QuickTapReflexGame />}
    </div>
  );
}

function ZenBubbleGame() {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const [score, setScore] = useState(0);
  const [combo, setCombo] = useState(0);
  const bubblesRef = useRef(
    Array.from({ length: 10 }, (_, idx) => ({
      id: idx,
      x: 0.12 + Math.random() * 0.76,
      y: Math.random(),
      r: 22 + Math.random() * 14,
      speed: 0.003 + Math.random() * 0.004,
    })),
  );

  useEffect(() => {
    let rafId = 0;
    const render = () => {
      const canvas = canvasRef.current;
      if (canvas) {
        const ctx = canvas.getContext('2d');
        if (ctx) {
          const w = canvas.width;
          const h = canvas.height;
          ctx.clearRect(0, 0, w, h);
          for (const b of bubblesRef.current) {
            b.y -= b.speed;
            if (b.y < -0.1) {
              b.y = 1.1;
              b.x = 0.12 + Math.random() * 0.76;
            }
            const cx = b.x * w;
            const cy = b.y * h;
            ctx.fillStyle = 'rgba(45, 212, 191, 0.25)';
            ctx.beginPath();
            ctx.arc(cx, cy, b.r, 0, Math.PI * 2);
            ctx.fill();
            ctx.strokeStyle = '#2DD4BF';
            ctx.lineWidth = 2.5;
            ctx.stroke();
          }
        }
      }
      rafId = window.requestAnimationFrame(render);
    };
    rafId = window.requestAnimationFrame(render);
    return () => window.cancelAnimationFrame(rafId);
  }, []);

  const handleTap = (e: MouseEvent<HTMLCanvasElement>) => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const rect = canvas.getBoundingClientRect();
    const x = ((e.clientX - rect.left) / rect.width) * canvas.width;
    const y = ((e.clientY - rect.top) / rect.height) * canvas.height;

    const hit = bubblesRef.current.find((b) => Math.hypot(x - b.x * canvas.width, y - b.y * canvas.height) <= b.r * 1.25);
    if (hit) {
      hit.y = 1.12;
      hit.x = 0.12 + Math.random() * 0.76;
      setScore((s) => s + 1);
      setCombo((c) => c + 1);
    } else {
      setCombo(0);
    }
  };

  return (
    <div className="space-y-3">
      <div className="flex items-center justify-between text-sm text-slate-300">
        <span>Tap floating bubbles to pop them.</span>
        <span className="font-mono-tabular font-semibold text-teal-400">
          Popped: {score} · Combo: {combo}
        </span>
      </div>
      <canvas
        ref={canvasRef}
        width={680}
        height={320}
        onClick={handleTap}
        data-testid="zen-bubbles-canvas"
        className="h-72 w-full cursor-pointer rounded-xl border border-slate-800 bg-slate-950 block"
      />
    </div>
  );
}

function PatternMemoryGame() {
  const [sequence, setSequence] = useState<number[]>(() => [Math.floor(Math.random() * 9)]);
  const [litTile, setLitTile] = useState<number | null>(null);
  const [showing, setShowing] = useState(true);
  const [cursor, setCursor] = useState(0);
  const [status, setStatus] = useState('Watch the highlighted tiles');

  useEffect(() => {
    let active = true;
    setShowing(true);
    setCursor(0);
    setStatus(`Watch level ${sequence.length}...`);

    const timers: number[] = [];
    sequence.forEach((tile, idx) => {
      timers.push(
        window.setTimeout(() => {
          if (active) setLitTile(tile);
        }, 500 + idx * 650),
      );
      timers.push(
        window.setTimeout(() => {
          if (active) setLitTile(null);
        }, 920 + idx * 650),
      );
    });
    timers.push(
      window.setTimeout(() => {
        if (active) {
          setShowing(false);
          setStatus(`Repeat all ${sequence.length} tile(s) in order`);
        }
      }, 600 + sequence.length * 650),
    );

    return () => {
      active = false;
      timers.forEach((id) => window.clearTimeout(id));
    };
  }, [sequence]);

  const handleTile = (idx: number) => {
    if (showing) return;
    if (sequence[cursor] === idx) {
      const nextCursor = cursor + 1;
      if (nextCursor >= sequence.length) {
        setSequence((prev) => [...prev, Math.floor(Math.random() * 9)]);
      } else {
        setCursor(nextCursor);
      }
    } else {
      setStatus('Missed tile — starting a fresh pattern!');
      setSequence([Math.floor(Math.random() * 9)]);
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between text-sm">
        <span className="text-slate-300">{status}</span>
        <span className="font-mono-tabular font-semibold text-teal-400">Level {sequence.length}</span>
      </div>
      <div className="mx-auto grid max-w-xs grid-cols-3 gap-3">
        {Array.from({ length: 9 }, (_, idx) => (
          <button
            key={idx}
            type="button"
            onClick={() => handleTile(idx)}
            className={`h-20 rounded-xl border font-mono-tabular text-lg font-bold transition-colors ${
              litTile === idx
                ? 'border-teal-300 bg-teal-400 text-slate-950'
                : 'border-slate-700 bg-slate-950 text-slate-300 hover:bg-slate-800'
            }`}
          >
            {idx + 1}
          </button>
        ))}
      </div>
    </div>
  );
}

function QuickTapReflexGame() {
  const [running, setRunning] = useState(false);
  const [timeLeft, setTimeLeft] = useState(60);
  const [hits, setHits] = useState(0);
  const [target, setTarget] = useState({ x: 50, y: 50 });

  useEffect(() => {
    if (!running) return;
    const id = window.setInterval(() => {
      setTimeLeft((prev) => {
        if (prev <= 1) {
          setRunning(false);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [running]);

  const hitTarget = () => {
    if (!running) return;
    setHits((h) => h + 1);
    setTarget({ x: 14 + Math.random() * 72, y: 18 + Math.random() * 64 });
  };

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3 text-sm">
        <span className="font-mono-tabular text-slate-200">
          Hits: <strong className="text-emerald-400">{hits}</strong> · Time left: <strong>{timeLeft}s</strong>
        </span>
        <button
          type="button"
          onClick={() => {
            setHits(0);
            setTimeLeft(60);
            setRunning(true);
            setTarget({ x: 18 + Math.random() * 64, y: 20 + Math.random() * 60 });
          }}
          className="min-h-[40px] rounded-xl bg-teal-700 px-4 text-xs font-semibold text-white hover:bg-teal-600"
        >
          {running ? 'Restart 60s Round' : 'Start 60s Round'}
        </button>
      </div>
      <div className="relative h-64 w-full overflow-hidden rounded-xl border border-slate-800 bg-slate-950">
        {running ? (
          <button
            type="button"
            onClick={hitTarget}
            aria-label="Tap target"
            style={{ left: `${target.x}%`, top: `${target.y}%` }}
            className="absolute h-14 w-14 -translate-x-1/2 -translate-y-1/2 rounded-full border-2 border-emerald-300 bg-emerald-500/85 text-xs font-bold text-slate-950 transition-transform active:scale-90"
          >
            TAP
          </button>
        ) : (
          <div className="flex h-full items-center justify-center text-sm text-slate-400">
            Press &ldquo;Start 60s Round&rdquo; to burn off restless craving energy.
          </div>
        )}
      </div>
    </div>
  );
}

function PersonalWhyPanel({ profile, stats }: { profile: QuitProfile; stats: QuitStats }) {
  const product = PRODUCT_META[profile.productType];
  const cards = [
    { title: 'Your Letter to Your Future Self', body: profile.personalLetter },
    { title: 'Core Motivations', body: profile.motivations.join(' · ') },
    {
      title: 'Money Already Protected',
      body: `${profile.currencySymbol}${stats.moneySaved.toFixed(2)} saved so far — do not trade your progress for 5 minutes of nicotine.`,
    },
    {
      title: 'Units You Have Turned Down',
      body: `${Math.floor(stats.unitsAvoided)} ${product.unitPlural} avoided since your quit timestamp.`,
    },
  ];
  const [idx, setIdx] = useState(0);
  const current = cards[idx];

  return (
    <div className="space-y-5 rounded-2xl border border-slate-800 bg-slate-900 p-6 sm:p-8">
      <div className="flex items-center justify-between text-xs text-teal-400">
        <span>Personal Why Deck</span>
        <span className="font-mono-tabular">
          Card {idx + 1} of {cards.length}
        </span>
      </div>
      {profile.motivationPhotoDataUrl && (
        <img
          src={profile.motivationPhotoDataUrl}
          alt="Your personal motivation"
          className="h-48 w-full rounded-xl object-cover"
        />
      )}
      <h2 className="text-2xl font-bold text-white">{current.title}</h2>
      <p className="text-base leading-relaxed text-slate-200">{current.body}</p>
      <div className="flex gap-3 pt-2">
        <button
          type="button"
          onClick={() => setIdx((i) => (i + cards.length - 1) % cards.length)}
          className="min-h-[44px] flex-1 rounded-xl border border-slate-700 text-sm font-medium text-slate-200 hover:bg-slate-800"
        >
          Previous Card
        </button>
        <button
          type="button"
          onClick={() => setIdx((i) => (i + 1) % cards.length)}
          className="min-h-[44px] flex-1 rounded-xl bg-teal-700 text-sm font-semibold text-white hover:bg-teal-600"
        >
          Next Card
        </button>
      </div>
    </div>
  );
}

function GroundingPanel() {
  const [checked, setChecked] = useState<boolean[]>([false, false, false, false, false]);
  const doneCount = checked.filter(Boolean).length;

  return (
    <div className="space-y-4 rounded-2xl border border-slate-800 bg-slate-900 p-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-xl font-bold text-white">5-4-3-2-1 Sensory Grounding</h2>
          <p className="mt-1 text-sm text-slate-400">Check each sense off slowly to break craving anxiety loops.</p>
        </div>
        <span className="font-mono-tabular text-sm font-semibold text-emerald-400">{doneCount}/5</span>
      </div>
      <div className="space-y-2.5">
        {GROUNDING_STEPS.map((step, i) => (
          <label
            key={step}
            className={`flex min-h-[54px] cursor-pointer items-center gap-3.5 rounded-xl border p-4 transition-colors ${
              checked[i]
                ? 'border-emerald-700 bg-emerald-950/40 text-emerald-100'
                : 'border-slate-800 bg-slate-950 text-slate-200 hover:bg-slate-800/70'
            }`}
          >
            <input
              type="checkbox"
              checked={checked[i]}
              onChange={() =>
                setChecked((prev) => prev.map((val, idx) => (idx === i ? !val : val)))
              }
              className="h-5 w-5 rounded accent-emerald-500"
            />
            <span className="text-sm font-medium">{step}</span>
          </label>
        ))}
      </div>
    </div>
  );
}

function BuddyPanel({ contacts }: { contacts: EmergencyContactRecord[] }) {
  const smsBody = encodeURIComponent(
    "Hey, I'm having a strong craving right now and could use a quick distraction.",
  );

  return (
    <div className="space-y-4 rounded-2xl border border-slate-800 bg-slate-900 p-6">
      <h2 className="text-xl font-bold text-white">Emergency Accountability Buddy</h2>
      <p className="text-sm text-slate-400">
        A 2-minute conversation with someone who knows your goal interrupts automatic relapse loops.
      </p>
      {contacts.length === 0 ? (
        <p className="rounded-xl border border-slate-800 bg-slate-950 p-4 text-sm text-slate-400">
          No emergency contacts saved yet. Add a buddy in Settings to enable 1-tap calling and pre-filled SMS.
        </p>
      ) : (
        <div className="space-y-3">
          {contacts.map((c) => (
            <div
              key={c.id}
              className="flex flex-wrap items-center justify-between gap-4 rounded-xl border border-slate-800 bg-slate-950 p-4"
            >
              <div>
                <p className="font-semibold text-white">{c.name}</p>
                <p className="text-xs text-slate-400">
                  {c.relationship} · {c.phoneNumber}
                </p>
              </div>
              <div className="flex gap-2">
                <a
                  href={`tel:${c.phoneNumber}`}
                  className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-slate-700 px-4 text-sm font-medium text-slate-200 hover:bg-slate-800"
                >
                  <Phone className="h-4 w-4" />
                  Call
                </a>
                <a
                  href={`sms:${c.phoneNumber}?body=${smsBody}`}
                  className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-teal-700 px-4 text-sm font-semibold text-white hover:bg-teal-600"
                >
                  <MessageSquare className="h-4 w-4" />
                  Send Pre-Filled SMS
                </a>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
