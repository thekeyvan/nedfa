# Nedfa: notes for AI agents

Nedfa teaches Dutch (A2–B1) to Persian speakers. One repository holds everything:

- `content/`: all lessons as JSON (Dutch + Persian side by side). **Read [docs/CONTENT.md](docs/CONTENT.md) before adding or changing content.**
- `app/`: the website, React Router 8 with server rendering (Dutch at `/`, Persian at `/fa/`), plus the content API at `/api/v1`.
- `src/`: the practice web app at `/leren` (React 19, renders in the browser) and the shared domain logic in `src/core/`.
- `ios-native/`: the native SwiftUI iPhone app. `npm run build:native` exports `content.json` from `content/` and generates the Xcode project.
- `android/`: the native Android app (Kotlin + Jetpack Compose), a port of `ios-native/` with the same rules and content file. `npm run build:android` builds the signed bundle for Google Play; see [android/README.md](android/README.md).
- `server.mjs`: the production server. It runs on our own server (not Railway) as the image of `deploy/Dockerfile`; a push to `main` that touches what goes into that image deploys it, after the checks (`.github/workflows/deploy.yml`; `.github/deploy/changed.sh` says what counts, keep it in step with `deploy/Dockerfile.dockerignore`). Read [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) before changing the workflow, the image, `server/schema.sql` or a setting. The server's setup is in a private repository. This repository is public: never write the server's addresses, users or paths here. Railway still deploys `main` to the old copy until it is removed about 6 January 2027. `server/` holds accounts (Sign in with Apple and Google, one account for both) and progress sync on Postgres; see [docs/ACCOUNT-SETUP.md](docs/ACCOUNT-SETUP.md).
- Analytics: anonymous Umami that we host (on Railway until 2027 begins, UTC; then on our own server), collected through `https://nedfa.nl/stats` (`server/stats.mjs`); see [docs/ANALYTICS.md](docs/ANALYTICS.md). Never send anything the learner typed or an account id.

## Content rules

1. One theme = `content/themes/<id>.json`; one grammar rule = `content/grammar/<id>.json`; register new files in `content/index.js`.
2. Ids are made from the Dutch (see `content/ids.js`) and are stored with learners' progress: never rename theme or rule ids, never reorder existing phrases or dialogue lines, and add `"id"` with the old value when fixing the Dutch of an existing word.
3. Persian only in `fa`, `exampleFa` and `fa.*`; Dutch fields hold Dutch only.
4. Always run `npm run content:check` and `npm test` after changes and fix every error.

## Checks

```sh
npm run content:check
npm test
npm run typecheck
npm run build
```

Commits use the GitHub noreply email `5063636+thekeyvan@users.noreply.github.com`.
