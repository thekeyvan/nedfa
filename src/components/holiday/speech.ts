import {useCallback, useEffect, useRef, useState} from 'react';
import {audioUrl, validSpeed, validVoice} from '@/core/audio-playback.js';

const preference = (key: string) => {
  try { return localStorage.getItem(key); } catch { return null; }
};

/** Bundled Dutch clips first; the holiday's newly added lines use only a local Dutch device voice. */
export function useHolidaySpeech() {
  const player = useRef<HTMLAudioElement | null>(null);
  const utterance = useRef<SpeechSynthesisUtterance | null>(null);
  const ticket = useRef(0);
  const [active, setActive] = useState<string | null>(null);
  const [message, setMessage] = useState('');
  const stop = useCallback(() => {
    ticket.current++;
    player.current?.pause();
    player.current = null;
    if (utterance.current && 'speechSynthesis' in window) window.speechSynthesis.cancel();
    utterance.current = null;
    setActive(null);
    setMessage('');
  }, []);
  useEffect(() => {
    // Voice inventories can load asynchronously; ask for the list before a learner's first tap.
    if ('speechSynthesis' in window) window.speechSynthesis.getVoices();
    return stop;
  }, [stop]);

  const play = useCallback((text: string) => {
    stop();
    setMessage('');
    const request = ticket.current;
    const finish = () => { if (request === ticket.current) setActive(null); };
    const unavailable = () => {
      if (request !== ticket.current) return;
      finish();
      setMessage('Geen Nederlandse stem beschikbaar. Kies een Nederlandse stem in de spraakinstellingen van je apparaat.');
    };
    const fallback = () => {
      if (request !== ticket.current) return;
      if (!('speechSynthesis' in window) || !('SpeechSynthesisUtterance' in window)) { unavailable(); return; }
      const voices = window.speechSynthesis.getVoices().filter(v => v.localService && /^nl(?:[-_]|$)/i.test(v.lang));
      const voice = voices.find(v => /^nl[-_]NL$/i.test(v.lang)) ?? voices[0];
      if (!voice) { unavailable(); return; }
      const speech = new SpeechSynthesisUtterance(text);
      utterance.current = speech;
      speech.voice = voice;
      speech.lang = voice.lang;
      speech.rate = .87;
      speech.onend = finish;
      speech.onerror = unavailable;
      try { window.speechSynthesis.speak(speech); } catch { unavailable(); }
    };
    setActive(text);
    const url = audioUrl(text, validVoice(preference('nederlands-audio-voice')));
    if (!url) { fallback(); return; }
    // /leren/feestdagen is a deeper web route; the existing catalog is relative to /leren.
    const element = new Audio(new URL(url, `${location.origin}/leren`).href);
    player.current = element;
    element.playbackRate = validSpeed(preference('nederlands-audio-speed'));
    element.preservesPitch = true;
    element.onended = finish;
    void element.play().catch(fallback);
  }, [stop]);

  return {play, stop, active, message};
}
export type HolidaySpeech = ReturnType<typeof useHolidaySpeech>;
