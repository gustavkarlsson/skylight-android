#!/usr/bin/env bash
# Copies the git-ignored files matched by .worktreeinclude from the main checkout to this worktree.
# Files that are missing in the main checkout, or that already exist here, are skipped.
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"
worktree="$(git rev-parse --show-toplevel)"
cd "$worktree"

# The main checkout is always listed first
main="$(git worktree list --porcelain | sed -n '1s/^worktree //p')"

if [[ "$main" == "$worktree" ]]; then
    echo "This is the main checkout, nothing to copy."
    exit 0
fi

if [[ ! -f .worktreeinclude ]]; then
    echo "No .worktreeinclude found, nothing to copy."
    exit 0
fi

# check-ignore keeps only files that are ignored here, so copies never show up as untracked.
# It exits with 1 when there are none.
git -C "$main" ls-files -z --others --ignored --exclude-from="$worktree/.worktreeinclude" |
    { git check-ignore -z --stdin || [[ $? -eq 1 ]]; } |
    while IFS= read -r -d '' file; do
        if [[ -e "$file" ]]; then
            echo "Skipped $file (already exists)"
        else
            mkdir -p "$(dirname "$file")"
            cp -p "$main/$file" "$file"
            echo "Copied $file"
        fi
    done
