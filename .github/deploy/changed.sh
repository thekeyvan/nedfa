#!/bin/bash
# Prints true when the image differs between the commit that is live and this one, else false.
# The live commit is recorded by the deploy job, so nothing is lost after a failed run or when
# several commits are pushed together.
# Env: LIVE (may be empty), GITHUB_SHA.
set -euo pipefail

# What deploy/Dockerfile takes in (deploy/Dockerfile.dockerignore), and the workflow itself.
# Left out: the scripts that only serve the phone apps, audio and content writing.
paths=(
    .github/workflows/deploy.yml deploy
    package.json package-lock.json server.mjs server app src content locales public
    scripts site.config.js react-router.config.ts vite.config.ts tsconfig.json tsconfig.sw.json
    ':(exclude)scripts/native' ':(exclude)scripts/*.py' ':(exclude)scripts/*.txt'
    ':(exclude)scripts/audio-texts.mjs' ':(exclude)scripts/content-check.mjs' ':(exclude)scripts/new-locale.mjs'
    ':(exclude)*.md'
)

if [[ -n ${LIVE:-} ]] && git cat-file -e "$LIVE^{commit}" 2>/dev/null && git diff --quiet "$LIVE" "$GITHUB_SHA" -- "${paths[@]}"; then
    echo false
else
    echo true
fi
