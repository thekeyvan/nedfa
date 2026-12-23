import {ArrowRight} from 'lucide-react';
import {MascotActor} from '@/components/game/mascot-actor';
import {sceneFor} from '@/lib/illustrations';
import {holidayHref} from '@/core/holiday.js';
import {cn} from '@/lib/utils';
import type {CSSProperties} from 'react';

type Scene = 'christmas' | 'invitation' | 'table' | 'midnight';

function Tree() {
  return (
    <svg viewBox="0 0 124 148" className="h-full max-w-[38%]" aria-hidden="true">
      <ellipse cx="62" cy="139" rx="50" ry="6" fill="#122840" opacity=".27" />
      <rect x="53" y="115" width="18" height="22" rx="5" fill="#c95a12" />
      <path d="M56 45 Q62 37 68 45 L116 118 Q121 128 107 130 L17 130 Q4 128 8 118Z" fill="#24865f" />
      <path d="M57 33 Q62 24 68 33 L102 92 Q108 103 96 105 L28 105 Q16 103 23 93Z" fill="#2e9e6a" />
      <path d="M57 21 Q62 12 68 21 L90 64 Q96 76 85 77 L39 77 Q28 75 34 64Z" fill="#4ab58b" />
      <g stroke="#fff4d6" strokeWidth="1.5">
        <circle cx="48" cy="61" r="7" fill="#f6c85f" /><circle cx="76" cy="91" r="8" fill="#f07a2a" />
        <circle cx="34" cy="112" r="7" fill="#fff4d6" /><circle cx="70" cy="120" r="7" fill="#f6c85f" />
      </g>
      <path d="m62 1 4.5 10 11 1-8 7 2 11-9.5-5.5-9.5 5.5 2-11-8-7 11-1Z" fill="#f6c85f" />
    </svg>
  );
}

function Snow() {
  return <div className="absolute inset-0 pointer-events-none" aria-hidden="true">{Array.from({length: 24}, (_, i) =>
    <span key={i} className="holiday-snow absolute rounded-full bg-white" style={{
      left: `${(i * 43 + 11) % 100}%`, top: `${(i * 29 + 3) % 96}%`, width: i % 3 + 2, height: i % 3 + 2,
      opacity: .35 + (i % 3) * .19, animationDelay: `${-(i % 6) * .4}s`,
    }} />)}</div>;
}

function Fireworks() {
  return <svg viewBox="0 0 340 155" preserveAspectRatio="xMidYMid slice" className="absolute inset-0 size-full" aria-hidden="true">
    {[[55, 55, '#f6c85f'], [170, 35, '#4ab58b'], [285, 53, '#f07a2a']].map(([x, y, color], i) => <g key={i} className="holiday-firework" style={{
      transformOrigin: `${x}px ${y}px`, animationDelay: `${i * .23}s`,
    } as CSSProperties} stroke={String(color)} strokeLinecap="round" strokeWidth="2">
      {Array.from({length: 12}, (_, r) => {
        const angle = r * Math.PI / 6;
        return <line key={r} x1={Number(x) + Math.cos(angle) * 11} y1={Number(y) + Math.sin(angle) * 11} x2={Number(x) + Math.cos(angle) * 25} y2={Number(y) + Math.sin(angle) * 25} />;
      })}
      <circle cx={x} cy={y} r={3} fill={String(color)} stroke="none" />
    </g>)}
  </svg>;
}

/** Same palette, illustrations and original 3D Nedfa mascot as the iPhone holiday screen. */
export function HolidayArt({scene = 'christmas', compact = false}: {scene?: Scene; compact?: boolean}) {
  const size = compact ? 'size-24 sm:size-28' : 'size-32 sm:size-36';
  return (
    <div aria-hidden="true" className={cn('relative isolate flex items-center justify-center gap-3 overflow-hidden rounded-[24px] bg-[#24416a] p-3', compact ? 'h-32' : 'h-[170px] sm:h-48')}>
      <span className="absolute -top-20 -right-6 size-48 rounded-full bg-white/5" /><span className="absolute -bottom-28 -left-12 size-52 rounded-full bg-white/5" />
      {scene === 'midnight' ? <Fireworks /> : <Snow />}
      {scene === 'christmas' ? <>
        <Tree />
        <MascotActor pose="wave" moment="greet" className={cn('z-10', compact ? 'size-28' : 'size-36 sm:size-40')} />
      </> : scene === 'midnight' ? <>
        <span className="absolute top-2 z-10 rounded-full bg-[#f6c85f] px-4 py-1 text-sm font-black tabular-nums text-[#24416a]">00:00</span>
        <MascotActor pose="cheer" className={cn('mt-5 -rotate-6', size)} /><MascotActor pose="wave" className={cn('mt-5 rotate-6', size)} />
      </> : <>
        <img src={sceneFor(scene === 'invitation' ? 'wonen' : 'eten-drinken')} alt="" className={cn('z-10 rounded-3xl bg-[#fcfaf6] object-cover', size)} />
        <MascotActor pose={scene === 'invitation' ? 'wave' : 'idle'} className={cn('z-10', size)} />
      </>}
    </div>
  );
}

export function HolidayBanner({lang = 'nl', className}: {lang?: 'nl' | 'fa'; className?: string}) {
  return (
    <a href={holidayHref} className={cn('group grid w-full gap-3 rounded-3xl border bg-card p-3 text-start shadow-sm transition hover:border-primary focus-visible:ring-[3px] focus-visible:ring-ring/50 sm:grid-cols-[200px_minmax(0,1fr)] sm:items-center', className)}>
      <HolidayArt compact />
      <div className="px-1 pb-1 sm:pe-3">
        <p className="text-xs font-extrabold tracking-wider text-xp-foreground uppercase">{lang === 'fa' ? 'ویژهٔ تعطیلات · A1–A2' : 'Feestdagen · Nederlands A1–A2'}</p>
        <h2 className="mt-1 text-xl font-black tracking-tight">{lang === 'fa' ? 'کریسمس و سال نو با ندفا' : 'Kerst & Nieuwjaar in Nederland'}</h2>
        <p className="mt-1 text-sm text-muted-foreground">{lang === 'fa' ? '۲۲ واژه و عبارت کاربردی، داستان تعاملی و آزمون کوتاه.' : '22 feestwoorden, een kort verhaal en een quiz met Farsi-uitleg.'}</p>
        <span className="mt-2 inline-flex items-center gap-2 text-sm font-bold text-primary">{lang === 'fa' ? 'شروع رایگان تمرین' : 'Start gratis'} <ArrowRight className={cn('size-4', lang === 'fa' && 'rotate-180')} aria-hidden /></span>
      </div>
    </a>
  );
}
