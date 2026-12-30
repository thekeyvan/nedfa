# Analytics (Umami)

Nedfa counts visits with [Umami](https://umami.is), which we host ourselves. It sets no cookies, stores no IP addresses and never links counts to an account. Learners can turn it off in Instellingen; on the web Do Not Track and Global Privacy Control also turn it off.

## How it runs

Until 2027 begins (00:00 UTC, when Umami's visitor ids change anyway) the site sends its counts to the Umami on Railway; from then on to the Umami on our own server, by itself. The old visits are brought over to it, and Railway's is removed about 6 January 2027.

| Piece | Where |
| --- | --- |
| Collect endpoint | `https://nedfa.nl/stats/api/send` → `server/stats.mjs` forwards it to Umami (`UMAMI_URL`) without going over the public internet on our own server |
| Website id | `0cbc91c6-7ae2-4c9a-9851-d005214361fa` (in `src/lib/stats.ts` and `ios-native/Nedfa/Services/Analytics.swift`), the same in both |
| Dashboard | private; the server's setup (a private repository) says where |

Because everything goes through nedfa.nl, the website's Content-Security-Policy stays `'self'` and ad blockers that block third-party trackers don't change the numbers much. If Umami is down, `/stats/api/send` answers 202 and the site carries on.

## What is counted

Page views: every public page (path only), and app screens as `/leren/<screen>[/<theme|rule|game>]` on the web and `/ios/<screen-name>` in the iPhone app (the same names as feedback reports).

Events (never anything the learner typed):

| Event | Data |
| --- | --- |
| `niveautest` | `niveau` (A0–B1), `overgeslagen` (chose "Ik begin bij nul") |
| `ronde klaar` | `soort`, `kaartjes`, `goed` |
| `spel klaar` | `spel`, `score` |
| `inloggen` / `koppelen` | `provider` (apple or google), counted when the learner starts it |
| `feedback` | `soort` (idee, probleem, compliment, anders) |
| `nieuws` | `journaal` (makkelijk, jeugd, nos), counted when the learner opens it on YouTube |

Debug builds of the iPhone app and the website on any host other than nedfa.nl send nothing.

## Adding an event

Web: `trackEvent('naam', {key: value})` from `src/lib/stats.ts`. iPhone: `Analytics.shared.event("naam", ["key": value])`. Use the same name on both, add it to the table above, and keep the data to counts and fixed choices.

## Updating Umami

Umami belongs to the server, not to this repository. Nedfa only uses `/script.js` and `/api/send`, so check that an upgrade changes neither.
