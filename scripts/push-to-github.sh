#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 1 ]; then
  echo "Usage: ./scripts/push-to-github.sh https://github.com/YOUR_USERNAME/YOUR_REPO.git"
  exit 1
fi

REMOTE_URL="$1"

git init
git add .
git commit -m "Initial Android app with GitHub APK build" || true
git branch -M main
git remote remove origin 2>/dev/null || true
git remote add origin "$REMOTE_URL"
git push -u origin main
