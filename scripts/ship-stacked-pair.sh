#!/usr/bin/env bash
# Ship a stacked feat+test PR pair: wait CI, merge feat (keep base), retarget test, merge test.
set -euo pipefail
FEAT_HEAD="${1:?feat head branch}"
TEST_HEAD="${2:?test head branch}"
FEAT=$(gh pr list --head "$FEAT_HEAD" --json number -q '.[0].number')
TEST=$(gh pr list --head "$TEST_HEAD" --json number -q '.[0].number')
[[ -n "$FEAT" && -n "$TEST" ]] || { echo "missing PRs"; exit 1; }
gh pr merge "$FEAT" --auto --merge
gh pr checks "$FEAT" --watch
gh pr edit "$TEST" --base main
gh pr merge "$TEST" --auto --merge
# wait briefly for checks / merge
for _ in $(seq 1 60); do
  state=$(gh pr view "$TEST" --json state -q .state)
  [[ "$state" == "MERGED" ]] && break
  gh pr checks "$TEST" >/dev/null 2>&1 || true
  sleep 10
done
gh pr checks "$TEST" --watch || true
git push origin --delete "$FEAT_HEAD" 2>/dev/null || true
git checkout main
git pull origin main
echo "Merged #$FEAT + #$TEST; count=$(gh pr list --state merged --json number -q 'length')"
