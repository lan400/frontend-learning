#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

if ! git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  echo "当前目录还不是 Git 仓库，请先执行 git init。"
  exit 1
fi

default_message="chore: sync $(date '+%Y-%m-%d %H:%M:%S')"
first_arg="${1:-}"
repo_url=""
commit_message="$default_message"

if git remote get-url origin >/dev/null 2>&1; then
  if [[ -n "$first_arg" ]]; then
    commit_message="$first_arg"
  fi
else
  case "$first_arg" in
    https://github.com/*|git@github.com:*|ssh://git@github.com/*)
      repo_url="$first_arg"
      shift || true
      commit_message="${1:-$default_message}"
      ;;
    *)
      echo "首次使用请执行：./push.sh <repo-url> [commit-message]"
      echo "例如：./push.sh https://github.com/lan400/xiaoshen-site.git 'feat: initial import'"
      exit 1
      ;;
  esac
fi

if [[ -n "$repo_url" ]]; then
  if git remote get-url origin >/dev/null 2>&1; then
    git remote set-url origin "$repo_url"
  else
    git remote add origin "$repo_url"
  fi
fi

branch="$(git branch --show-current)"
if [[ -z "$branch" ]]; then
  branch="main"
fi

git add -A

if git diff --cached --quiet; then
  echo "没有新的改动需要提交，直接推送当前分支。"
else
  git commit -m "$commit_message"
fi

git push -u origin "$branch"
