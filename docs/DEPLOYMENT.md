# How Nedfa goes live

nedfa.nl runs on our own server since 30 December 2026. **A push to `main` puts it live by itself.** The first part is for people; the second for coding agents. This repository is public, so the server's addresses, users and paths are not here but in a private repository.

A fork deploys nothing: the keys are not in it. For your own copy see "Run your own copy" in the [README](../README.md); `deploy/Dockerfile` builds an image that runs anywhere.

## For people

### What happens after a push to `main`

1. **Check.** The tests and the build. If one fails, nothing goes live.
2. **Pick.** GitHub looks whether the site changed since the version that is live.
3. **Build.** One image from `deploy/Dockerfile`.
4. **Deploy.** The old version keeps running until the new one is healthy.
5. **Check again.** GitHub asks https://nedfa.nl/health whether it answers.

It takes about 5 minutes. When something fails, GitHub sends an email, and the run's page says in plain words what happened: <https://github.com/thekeyvan/nedfa/actions>.

New lessons and translations are part of the site, so they go live the same way. The iPhone and Android apps go through the App Store and Google Play. A change to only docs or the phone apps updates nothing here.

### Where to look

| Question | Place |
|---|---|
| Is it up? How many people practised? | the owners' Telegram bot: `/status`, `/apps` |
| Did my update go live? | GitHub, Actions |
| Visits | [ANALYTICS.md](ANALYTICS.md) |
| Feedback | https://nedfa.nl/beheer, [FEEDBACK.md](FEEDBACK.md) |

### Common jobs

Deploy again without a change:

```bash
gh workflow run deploy.yml -R thekeyvan/nedfa
```

Going back to the version before, reading logs and changing a setting are done on the server; the private repository's `docs/README.md` has the commands. GitHub does not know about such a rollback, so the next push deploys over it: revert the bad commit on `main` too.

### Once a year

The key `ci-nedfa` with which GitHub gets in ends after a year (made on 30 December 2026). In Cloudflare: Zero Trust > Access controls > Service credentials > `ci-nedfa` > Refresh.

## For coding agents

- **A push to `main` is a release.** Push or merge to `main` only when the owner says so. Branches and pull requests run the checks and deploy nothing.
- The workflow is `.github/workflows/deploy.yml`. `.github/deploy/changed.sh` decides whether the image changed, by comparing with the commit that is live (GitHub's deployments of the environment `live`). When you change what goes into the image (`deploy/Dockerfile`, `deploy/Dockerfile.dockerignore`), change the paths there too and run `.github/deploy/changed.test.sh`.
- **Keys.** The secrets are in the GitHub environment `production`, which only `main` may use. Keep the workflow's triggers to `push` on `main` and `workflow_dispatch`: never `pull_request` or `pull_request_target`. Only the `deploy` job may use the secrets, and it runs no code of this repository. Actions are pinned by commit.
- **The log is public.** Never print what the server answers, a setting, an address or a path.
- **Database.** The server applies `server/schema.sql` at every start, before the new version is healthy. If it then fails, the old version goes on with the new tables: only add, and remove in a later release.
- **Settings** live on the server and are read as environment variables. A new one must be added to the server's private repository first.
- Until about 6 January 2027 the old copy on Railway still exists as a way back; Railway also deploys `main` there. Visits are counted on Railway until 2027 begins ([ANALYTICS.md](ANALYTICS.md)).
