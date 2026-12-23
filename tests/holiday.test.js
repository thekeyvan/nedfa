import test from 'node:test';
import assert from 'node:assert/strict';
import {christmas, newYear, chapters, quiz, isHolidayFeatured, holidayHref} from '../src/core/holiday.js';

test('holiday promotion uses Amsterdam midnight boundaries and deep link stays stable', () => {
  assert.equal(holidayHref, '/leren/feestdagen');
  for (const [timestamp, expected] of [['2026-12-19T22:59:59Z', false], ['2026-12-19T23:00:00Z', true], ['2026-12-31T23:00:00Z', true], ['2027-01-04T22:59:59Z', true], ['2027-01-04T23:00:00Z', false], ['2027-06-22T12:00:00Z', false]]) {
    assert.equal(isHolidayFeatured(new Date(timestamp)), expected, timestamp);
  }
});

test('holiday contains 22 unique bilingual phrases and every dialogue has two meaningful replies', () => {
  const phrases = [...christmas, ...newYear];
  assert.equal(phrases.length, 22);
  assert.equal(new Set(phrases.map(p => p.nl)).size, 22);
  const checkPhrase = p => { assert.ok(p.nl.trim()); assert.match(p.fa, /[\u0600-\u06ff]/u); };
  phrases.forEach(checkPhrase);
  assert.equal(chapters.length, 3);
  assert.equal(chapters.flatMap(c => c.turns).length, 6);
  chapters.flatMap(c => c.turns).forEach(t => {
    checkPhrase(t.question);
    assert.equal(t.choices.length, 2);
    t.choices.forEach(c => { checkPhrase(c.line); checkPhrase(c.reply); });
    assert.notEqual(t.choices[0].reply.nl, t.choices[1].reply.nl);
  });
});

test('holiday quiz includes three multiple-choice questions with correct answers', () => {
  assert.equal(quiz.length, 3);
  assert.deepEqual(quiz.map(q => q.choices[q.correct]), ['Fijne kerstdagen!', 'Nee, dank je. Ik zit vol.', 'Gelukkig nieuwjaar!']);
  for (const q of quiz) { assert.equal(q.choices.length, 3); assert.ok(q.fa); }
});
