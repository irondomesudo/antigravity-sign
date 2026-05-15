#!/usr/bin/env bash
# ============================================================
# deploy-flow.sh — Branch → Commit → Push → PR (merge triggers CI/CD)
# Usage: ./scripts/deploy-flow.sh [JIRA-KEY] [description]
# ============================================================
set -euo pipefail
JIRA_KEY="${1:-}"; DESCRIPTION="${2:-}"; BASE_BRANCH="${3:-develop}"
RED='\033[0;31m'; GREEN='\033[0;32m'; CYAN='\033[0;36m'; BOLD='\033[1m'; MAGENTA='\033[0;35m'; RESET='\033[0m'
info()    { echo -e "${CYAN}[INFO]${RESET} $*"; }
success() { echo -e "${GREEN}  ✓  ${RESET} $*"; }
die()     { echo -e "${RED}[ERR]${RESET}  $*" >&2; exit 1; }
step()    { echo -e "\n${BOLD}${MAGENTA}━━━ $* ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${RESET}"; }
command -v gh &>/dev/null || die "GitHub CLI required"
REPO_ROOT=$(git rev-parse --show-toplevel) && cd "$REPO_ROOT"
TIMESTAMP=$(date +%Y%m%d-%H%M)
BRANCH="feature/${JIRA_KEY:-ci}-${TIMESTAMP}"

step "Step 1: Creating Branch"
git fetch origin "$BASE_BRANCH" --quiet 2>/dev/null || true
git checkout "$BASE_BRANCH" --quiet 2>/dev/null || true
git checkout -b "$BRANCH"
success "Branch: $BRANCH"

step "Step 2: Commit"
git add -A
COMMIT_DESC="${DESCRIPTION:-add CI/CD with tests and deployment}"
git commit -m "feat(pipeline): ${JIRA_KEY:+${JIRA_KEY} }${COMMIT_DESC}"
success "Committed"

step "Step 3: Push"
git push -u origin "$BRANCH" 2>/dev/null || git push -u fork "$BRANCH"
success "Pushed"

step "Step 4: Create PR"
PR_URL=$(gh pr create --base "$BASE_BRANCH" --head "$BRANCH" \
  --title "${JIRA_KEY:+[${JIRA_KEY}] }${COMMIT_DESC}" \
  --body "## Changes
- GitHub Actions CI/CD workflow
- Unit tests for all 4 microservices
- Automated deployment to Azure AKS

## Flow: PR Merged → Tests → Docker Build → Deploy to Cloud
${JIRA_KEY:+Closes ${JIRA_KEY}}" --assignee @me 2>&1)
success "PR: $PR_URL"

step "Done"
echo -e "  Branch: ${BOLD}$BRANCH${RESET}"
echo -e "  PR:     ${BOLD}$PR_URL${RESET}"
echo -e "\n  On merge → GitHub Actions runs: Tests → Build → Deploy to AKS"
