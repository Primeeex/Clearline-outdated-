import { useEffect, useRef } from 'react';
import { Download, X } from 'lucide-react';
import { PRODUCT_META, QuitProfile, QuitStats } from '../lib/types';

interface ShareMilestoneModalProps {
  headline: string;
  subtitle: string;
  profile: QuitProfile;
  stats: QuitStats;
  onClose: () => void;
}

export function ShareMilestoneModal({
  headline,
  subtitle,
  profile,
  stats,
  onClose,
}: ShareMilestoneModalProps) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const w = 1080;
    const h = 1350;
    canvas.width = w;
    canvas.height = h;

    const grad = ctx.createLinearGradient(0, 0, w, h);
    grad.addColorStop(0, '#0F172A');
    grad.addColorStop(0.55, '#0F766E');
    grad.addColorStop(1, '#115E59');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, w, h);

    ctx.fillStyle = 'rgba(255,255,255,0.08)';
    ctx.beginPath();
    ctx.roundRect(64, 64, w - 128, h - 128, 44);
    ctx.fill();

    ctx.fillStyle = '#2DD4BF';
    ctx.font = '700 34px "Plus Jakarta Sans", sans-serif';
    ctx.fillText('CLEARLINE', 120, 168);

    ctx.fillStyle = '#FFFFFF';
    ctx.font = '700 62px "Plus Jakarta Sans", sans-serif';
    drawWrapped(ctx, headline, 120, 290, w - 240, 76);

    ctx.fillStyle = '#CCFBF1';
    ctx.font = '400 32px "Plus Jakarta Sans", sans-serif';
    drawWrapped(ctx, subtitle, 120, 500, w - 240, 46);

    const totalDays = stats.duration.isFuture ? 0 : Math.floor(stats.duration.totalSeconds / 86400);
    const product = PRODUCT_META[profile.productType];
    const items = [
      { label: 'SMOKE-FREE TIME', val: `${totalDays}d ${stats.duration.hours}h ${stats.duration.minutes}m` },
      { label: 'MONEY SAVED', val: `${profile.currencySymbol}${stats.moneySaved.toFixed(2)}` },
      { label: `${product.unitPlural.toUpperCase()} AVOIDED`, val: `${Math.floor(stats.unitsAvoided)}` },
      { label: 'LIFE REGAINED (EST.)', val: `${Math.floor(stats.lifeRegainedMinutes / 60)} hrs` },
    ];

    items.forEach((item, idx) => {
      const col = idx % 2;
      const row = Math.floor(idx / 2);
      const x = 120 + col * 430;
      const y = 720 + row * 210;
      ctx.fillStyle = 'rgba(15,23,42,0.34)';
      ctx.beginPath();
      ctx.roundRect(x, y, 400, 178, 28);
      ctx.fill();

      ctx.fillStyle = '#99F6E4';
      ctx.font = '600 22px "Plus Jakarta Sans", sans-serif';
      ctx.fillText(item.label, x + 28, y + 60);

      ctx.fillStyle = '#FFFFFF';
      ctx.font = '700 44px "JetBrains Mono", monospace';
      ctx.fillText(item.val, x + 28, y + 128);
    });

    ctx.fillStyle = 'rgba(255,255,255,0.75)';
    ctx.font = '500 24px "Plus Jakarta Sans", sans-serif';
    ctx.fillText('100% Offline & Open Source  ·  github.com/Primeeex/Clearline', 120, h - 115);
  }, [headline, subtitle, profile, stats]);

  const handleDownload = () => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const url = canvas.toDataURL('image/png');
    const a = document.createElement('a');
    a.href = url;
    a.download = `clearline-milestone-${Date.now()}.png`;
    a.click();
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 p-4 backdrop-blur-sm"
      role="dialog"
      aria-modal="true"
      aria-label="Share Milestone Card"
    >
      <div className="amoled-surface w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-xl dark:border-slate-800 dark:bg-slate-900">
        <div className="mb-4 flex items-center justify-between">
          <h3 className="text-lg font-semibold text-slate-900 dark:text-slate-100">Shareable Milestone Card</h3>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close share modal"
            className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl text-slate-500 transition-colors hover:bg-slate-100 hover:text-slate-900 dark:text-slate-400 dark:hover:bg-slate-800 dark:hover:text-slate-100"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="overflow-hidden rounded-xl border border-slate-200 dark:border-slate-800">
          <canvas ref={canvasRef} data-testid="milestone-share-canvas" className="h-auto w-full block" />
        </div>

        <div className="mt-5 flex items-center justify-end gap-3">
          <button
            type="button"
            onClick={onClose}
            className="min-h-[44px] rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800"
          >
            Close
          </button>
          <button
            type="button"
            onClick={handleDownload}
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-teal-700 px-4 py-2 text-sm font-semibold text-white transition-colors hover:bg-teal-800"
          >
            <Download className="h-4 w-4" />
            Download PNG Card
          </button>
        </div>
      </div>
    </div>
  );
}

function drawWrapped(
  ctx: CanvasRenderingContext2D,
  text: string,
  x: number,
  y: number,
  maxWidth: number,
  lineHeight: number,
) {
  const words = text.split(' ');
  let line = '';
  let currY = y;
  for (const word of words) {
    const candidate = line ? `${line} ${word}` : word;
    if (ctx.measureText(candidate).width > maxWidth && line) {
      ctx.fillText(line, x, currY);
      line = word;
      currY += lineHeight;
    } else {
      line = candidate;
    }
  }
  if (line) ctx.fillText(line, x, currY);
}
