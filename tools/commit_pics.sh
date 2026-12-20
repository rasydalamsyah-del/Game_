#!/usr/bin/env bash
# Put a run's pictures on the branch: start from the branch as it is now, replace DEST's pictures with SRC's
# (plus the given text files), commit and push; if another job pushed first, start again from its commit.
# Usage: commit_pics.sh SRC DEST MESSAGE [extra files in SRC...]
set -u
SRC="$1"; DEST="$2"; MSG="$3"; shift 3
REF="${GITHUB_REF_NAME}"
git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
for i in 1 2 3 4 5 6; do
  git fetch -q origin "$REF" && git reset -q --hard "origin/$REF" || { sleep 5; continue; }
  mkdir -p "$DEST"
  rm -f "$DEST"/*.png
  cp "$SRC"/*.png "$DEST"/ 2>/dev/null || true
  for f in "$@"; do cp "$SRC/$f" "$DEST"/ 2>/dev/null || true; done
  git add "$DEST"
  git commit -q -m "$MSG" || { echo "No change in $DEST."; exit 0; }
  if git push -q origin "HEAD:$REF"; then echo "Pushed $DEST."; exit 0; fi
  sleep $((5 + i * 3))
done
echo "Could not push $DEST after several tries."
exit 1
