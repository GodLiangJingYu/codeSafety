# Initialization Workflow (AI-Readable)

**PROTOCOL**: Execute this sequence at the start of EVERY new task/session.

## Phase 1: Environment Check
1. **Verify Location**: Run `pwd` to confirm working directory.
2. **Check Status**: Run `git status` to check for uncommitted changes.
   - IF clean: Proceed.
   - IF dirty: ASK USER whether to stash, commit, or discard changes.
3. **Update Base**: 
   - `git checkout main` (or `master`/`dev` as appropriate).
   - `git pull` to ensure latest code.

## Phase 2: Branching Strategy
1. **Naming Convention**: `type/short-description`
   - Types: `feature/`, `fix/`, `hotfix/`, `docs/`, `refactor/`
   - Example: `feature/user-login`, `fix/nav-bar-crash`
2. **Creation**:
   - `git checkout -b <branch-name>`
   - DO NOT work directly on `main` or `master`.

## Phase 3: Dependency Check
1. Check `package.json` (or equivalent) for new dependencies.
2. If `package-lock.json` / `yarn.lock` changed in last pull, run install command (`npm install`, `yarn`, `pip install`, etc.).

## Phase 4: Task Analysis
1. Read relevant files to build context (`ls`, `cat`, or specialized read tools).
2. Create a TODO list (`todowrite` if available) breaking down the task into atomic steps.
