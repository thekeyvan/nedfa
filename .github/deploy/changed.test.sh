#!/bin/bash
# changed.sh against real git histories. Run: .github/deploy/changed.test.sh
set -euo pipefail

changed=$(cd "$(dirname "$0")" && pwd)/changed.sh
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
cd "$work"
git init -q
git config user.email test@example.com
git config user.name test
commit() { # FILE...
    local file
    for file in "$@"; do
        mkdir -p "$(dirname "$file")"
        echo "$RANDOM$RANDOM" >>"$file"
    done
    git add -A
    git commit -q -m change
}
failed=0
expect() { # NAME WANT LIVE
    local got
    got=$(LIVE=$3 GITHUB_SHA=$(git rev-parse HEAD) "$changed")
    if [[ $got == "$2" ]]; then
        echo "ok: $1"
    else
        echo "FAIL: $1: got $got, want $2"
        failed=1
    fi
}
head_sha() { git rev-parse HEAD; }

commit server.mjs app/a.tsx README.md
expect "nothing recorded" true ""
expect "nothing new" false "$(head_sha)"
expect "the live commit is gone" true 0123456789012345678901234567890123456789

live=$(head_sha)
commit ios-native/Nedfa/a.swift ios/a android/a.kt docs/a.md docs/design/img/a.png README.md CONTRIBUTING.md \
    tests/a.test.js scripts/native/export-content.mjs scripts/generate-audio.py scripts/audio-requirements.txt \
    scripts/content-check.mjs content/a.md .github/workflows/checks.yml .github/deploy/changed.sh capacitor.config.ts
expect "phone apps, docs, tests and tools" false "$live"

for file in server.mjs server/api.mjs app/a.tsx src/a.ts content/themes/a.json locales/fa.json public/a.mp3 \
    scripts/site-images.mjs package-lock.json vite.config.ts deploy/Dockerfile .github/workflows/deploy.yml; do
    live=$(head_sha)
    commit "$file"
    expect "$file" true "$live"
done

# Several commits in one push, the last one only docs.
live=$(head_sha)
commit app/a.tsx
commit docs/a.md
expect "several commits in one push" true "$live"

exit $failed
