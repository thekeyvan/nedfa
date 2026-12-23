import {useState} from 'react';
import {ArrowLeft, ArrowRight, BookOpen, Check, Volume2, X} from 'lucide-react';
import {Button} from '@/components/ui/button';
import {MascotActor} from '@/components/game/mascot-actor';
import {HolidayArt} from '@/components/holiday/art';
import {useHolidaySpeech, type HolidaySpeech} from '@/components/holiday/speech';
import {chapters, christmas, newYear, quiz, type HolidayPhrase} from '@/core/holiday.js';
import {cn} from '@/lib/utils';

const sections = [
  {id: 'story', label: 'Verhaal', title: 'Jouw eerste oud & nieuw', fa: 'به مهمونی سال نو دعوت شدی! دیالوگت رو خودت انتخاب کن.'},
  {id: 'christmas', label: 'Kerst', title: 'Kerst in Nederland', fa: 'واژه‌ها و جمله‌های کاربردی برای کریسمس'},
  {id: 'newYear', label: 'Oud & nieuw', title: 'Oud & nieuw', fa: 'آمادهٔ شب سال نو و تبریک گفتن به هلندی شو.'},
  {id: 'quiz', label: 'Quiz', title: 'Wat weet je nog?', fa: 'عبارت مناسب هر موقعیت رو انتخاب کن.'},
] as const;
type Part = (typeof sections)[number]['id'];

function Fa({children, className}: {children: string; className?: string}) {
  return <p lang="fa" dir="rtl" className={cn('font-fa text-sm leading-7 text-muted-foreground', className)}>{children}</p>;
}
const card = 'rounded-3xl border border-border bg-card p-4 shadow-sm';
const eyebrow = 'text-xs font-extrabold uppercase tracking-wider text-muted-foreground';

function Listen({text, speech}: {text: string; speech: HolidaySpeech}) {
  return <button type="button" className={cn('grid size-11 shrink-0 place-items-center rounded-full bg-info-soft text-info-foreground transition hover:bg-info focus-visible:ring-[3px] focus-visible:ring-ring/50', speech.active === text && 'ring-2 ring-primary')} aria-label={`Luister: ${text}`} onClick={() => speech.play(text)}><Volume2 className="size-5" aria-hidden /></button>;
}

function Phrase({phrase, speech}: {phrase: HolidayPhrase; speech: HolidaySpeech}) {
  return <div className="flex items-start gap-3"><div className="min-w-0 flex-1"><p className="font-bold">{phrase.nl}</p><Fa>{phrase.fa}</Fa></div><Listen text={phrase.nl} speech={speech} /></div>;
}

function Vocabulary({phrases, speech}: {phrases: HolidayPhrase[]; speech: HolidaySpeech}) {
  return <ul className={cn(card, 'divide-y divide-border py-0')}>{phrases.map(phrase => <li key={phrase.nl} className="py-3"><Phrase phrase={phrase} speech={speech}/></li>)}</ul>;
}

const storyTurns = chapters.flatMap((chapter, i) => chapter.turns.map(turn => ({chapter, chapterIndex: i, turn})));

function Progress({done, total}: {done: number; total: number}) {
  return <div role="progressbar" aria-label="Voortgang" aria-valuenow={done} aria-valuemin={0} aria-valuemax={total} className="h-3 rounded-full bg-muted"><div className="h-full rounded-full bg-success transition-[width] motion-reduce:transition-none" style={{width: `${done / total * 100}%`}} /></div>;
}

function Story({speech, review}: {speech: HolidaySpeech; review: () => void}) {
  const [step, setStep] = useState(0);
  const [selected, setSelected] = useState<number | null>(null);
  const [complete, setComplete] = useState(false);
  const current = storyTurns[step];
  const next = () => {
    speech.stop();
    setSelected(null);
    if (step === storyTurns.length - 1) setComplete(true);
    else setStep(step + 1);
  };
  if (complete) return <div className={cn(card, 'space-y-4 text-center')}><HolidayArt scene="midnight" /><h2 className="text-2xl font-black">Gelukkig nieuwjaar!</h2><Fa className="text-center">آفرین! هر سه موقعیت رو به هلندی پشت سر گذاشتی.</Fa><Button game size="xl" className="w-full" onClick={review}><BookOpen />Bekijk de woorden</Button><Button game size="xl" variant="outline" className="w-full" onClick={() => {speech.stop();setStep(0);setSelected(null);setComplete(false);}}>Speel opnieuw</Button></div>;
  return <div className="space-y-4">
    <div className="flex items-center justify-between"><p className={eyebrow}>Scène {current.chapterIndex + 1} van {chapters.length}</p><span className="text-sm font-bold text-muted-foreground">{step + 1}/{storyTurns.length}</span></div>
    <Progress done={step} total={storyTurns.length} />
    <HolidayArt key={current.chapter.id} scene={current.chapter.id} />
    <div><h2 className="text-2xl font-black">{current.chapter.title}</h2><Fa>{current.chapter.subtitle}</Fa></div>
    <div className={cn(card, 'space-y-2')}><div className="flex items-center gap-2"><MascotActor pose="wave" className="size-12 rounded-xl bg-xp-soft" /><span className={cn(eyebrow, 'text-primary')}>Mila</span></div><Phrase phrase={current.turn.question} speech={speech} /></div>
    <p className={eyebrow}>Wat zeg jij?</p>
    <div className="grid gap-3">{current.turn.choices.map((choice, i) => <button key={i} type="button" aria-pressed={selected === i} disabled={selected !== null} onClick={() => {setSelected(i);speech.play(choice.line.nl);}} className={cn(card, 'flex items-start gap-3 text-left shadow-[0_4px_0_var(--border)] disabled:cursor-default focus-visible:ring-[3px] focus-visible:ring-ring/50', selected === i ? 'border-success bg-success-soft shadow-[0_4px_0_var(--success-edge)]' : 'enabled:hover:border-primary')}><div className="min-w-0 flex-1"><span className="block font-bold">{choice.line.nl}</span><Fa>{choice.line.fa}</Fa></div>{selected === i && <Check className="size-5 shrink-0 text-success-foreground" aria-hidden />}</button>)}</div>
    {selected !== null && <div className="space-y-3" aria-live="polite">
      <div className={cn(card, 'space-y-2 border-success/30 bg-success-soft')}><span className="flex items-center gap-2"><MascotActor pose="cheer" className="size-12" /><span className={cn(eyebrow, 'text-success-foreground')}>Mila antwoordt</span></span><Phrase phrase={current.turn.choices[selected].reply} speech={speech} /></div>
      <Button game size="xl" className="w-full" onClick={next}>{step === storyTurns.length - 1 ? 'Vier het nieuwe jaar!' : 'Verder'}<ArrowRight /></Button>
    </div>}
  </div>;
}

function Quiz({speech}: {speech: HolidaySpeech}) {
  const [index, setIndex] = useState(0);
  const [selected, setSelected] = useState<number | null>(null);
  const [score, setScore] = useState(0);
  const question = quiz[index];
  if (!question) return <div className={cn(card, 'space-y-4 text-center')}><MascotActor pose="cheer" moment="double" stars className="mx-auto my-2 size-28" /><h2 className="text-3xl font-black">{score}/{quiz.length} goed!</h2><Fa className="text-center">آفرین! دوباره تمرین کن تا همهٔ عبارت‌ها یادت بمونه.</Fa><Button game size="xl" className="w-full" onClick={() => {speech.stop();setIndex(0);setScore(0);setSelected(null);}}>Opnieuw</Button></div>;
  return <div className={cn(card, 'space-y-4')}>
    <p className={eyebrow}>Vraag {index + 1} van {quiz.length}</p><Progress done={index} total={quiz.length} />
    <div className="flex items-center gap-3"><MascotActor key={selected === null ? 'question' : 'answer'} pose={selected === null ? 'think' : selected === question.correct ? 'cheer' : 'oops'} moment={selected === null ? undefined : selected === question.correct ? 'hop' : 'nope'} className="size-16" /><div><h2 className="text-lg font-black">{question.prompt}</h2><Fa>{question.fa}</Fa></div></div>
    <div className="space-y-3">{question.choices.map((choice, i) => <button key={choice} type="button" disabled={selected !== null} aria-pressed={selected === i} onClick={() => {setSelected(i);if (i === question.correct) setScore(score + 1);speech.play(choice);}} className={cn('flex w-full items-center justify-between gap-2 rounded-2xl border px-4 py-3 text-left font-bold shadow-[0_3px_0_var(--border)] focus-visible:ring-[3px] focus-visible:ring-ring/50 enabled:hover:border-primary', selected !== null && i === question.correct ? 'border-success bg-success-soft' : selected === i ? 'border-destructive bg-destructive-soft' : 'bg-card')}><span>{choice}</span>{selected !== null && (i === question.correct ? <Check className="size-5 shrink-0 text-success-foreground" aria-hidden /> : i === selected ? <X className="size-5 shrink-0 text-destructive-foreground" aria-hidden /> : null)}</button>)}</div>
    {selected !== null && <div aria-live="polite" className="space-y-3"><Fa className={selected === question.correct ? 'text-success-foreground' : 'text-destructive-foreground'}>{selected === question.correct ? 'درسته، آفرین!' : 'جواب درست رو ببین و یک بار دیگه گوش کن.'}</Fa>{selected !== question.correct && <Button variant="ghost" className="whitespace-normal" onClick={() => speech.play(question.choices[question.correct])}><Volume2 />Luister naar het juiste antwoord</Button>}<Button game size="xl" className="w-full" onClick={() => {speech.stop();setIndex(index + 1);setSelected(null);}}>Verder<ArrowRight /></Button></div>}
  </div>;
}

export function HolidayScreen() {
  const [part, setPart] = useState<Part>('story');
  const speech = useHolidaySpeech();
  const section = sections.find(s => s.id === part)!;
  const change = (next: Part) => {if (part !== next) {speech.stop();setPart(next);window.scrollTo({top: 0, behavior: 'instant'});}};
  return <main className="mx-auto min-h-dvh w-full max-w-xl space-y-4 px-4 pt-4 pb-10 sm:px-6 sm:pt-7" id="main">
    <header className="flex items-center justify-between gap-4"><a href="/leren" className="inline-flex min-h-11 items-center gap-2 rounded-xl text-sm font-bold text-muted-foreground hover:text-primary focus-visible:ring-[3px] focus-visible:ring-ring/50"><ArrowLeft className="size-5" />Vandaag</a><p className="font-extrabold">Feestdagen</p><a href="/" className="grid size-11 place-items-center rounded-full text-muted-foreground hover:bg-muted" aria-label="Sluiten, naar de Nedfa-homepage"><X className="size-5" /></a></header>
    {part !== 'story' && <HolidayArt scene={part === 'christmas' ? 'christmas' : 'midnight'} />}
    <div><p className={cn(eyebrow, 'text-xp-foreground')}>Feestdagen · Nederlands A1–A2</p><h1 className="mt-1 text-3xl font-black tracking-tight sm:text-4xl">{section.title}</h1><Fa>{section.fa}</Fa></div>
    <nav aria-label="Onderdeel" className="grid grid-cols-4 gap-1 rounded-2xl border bg-card p-1.5">{sections.map(s => <button key={s.id} type="button" aria-pressed={part === s.id} className={cn('min-h-11 rounded-xl px-1 text-xs font-bold transition focus-visible:ring-[3px] focus-visible:ring-ring/50 sm:text-sm', part === s.id ? 'bg-primary text-primary-foreground' : 'text-muted-foreground hover:bg-muted')} onClick={() => change(s.id)}>{s.label}</button>)}</nav>
    {part === 'story' ? <Story speech={speech} review={() => change('newYear')} /> : part === 'christmas' ? <Vocabulary phrases={christmas} speech={speech} /> : part === 'newYear' ? <Vocabulary phrases={newYear} speech={speech} /> : <Quiz speech={speech} />}
    {speech.message && <p role="status" className="fixed bottom-4 left-4 right-4 z-50 mx-auto max-w-lg rounded-2xl border border-info bg-info-soft p-3 text-sm text-info-foreground shadow-lg">{speech.message}</p>}
    <footer className="pt-3 text-center text-xs text-muted-foreground">Nedfa · Nederlands met uitleg in het Farsi</footer>
  </main>;
}
