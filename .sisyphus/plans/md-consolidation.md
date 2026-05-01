# MD Files Consolidation & Deduplication

## TL;DR

> **Quick Summary**: Remove duplicate markdown files by keeping sub-directory versions, and merge script-specific README content into the root README to create a unified documentation structure.
> 
> **Deliverables**:
> - Deleted root `API_STANDARD.md`
> - Deleted root `FRONTEND_GUIDE.md`
> - Merged `scripts/README.md` content into root `README.md`
> - Deleted `scripts/README.md`
> 
> **Estimated Effort**: Quick
> **Parallel Execution**: NO - sequential
> **Critical Path**: Task 1 → Task 2 → Task 3

---

## Context

### Original Request
Analyze and consolidate markdown files across the project, keeping sub-directory versions of duplicates, while merging the READMEs (ignoring `.sisyphus/`, `docs/`).

### Interview Summary
**Key Decisions**:
- **API_STANDARD**: Root and `backend_ljy/` versions are 100% identical. User decided to **keep** the sub-directory version.
- **FRONTEND_GUIDE**: Root and `backend_ljy/` versions are 100% identical. User decided to **keep** the sub-directory version.
- **README**: Root `README.md` and `scripts/README.md` have overlap but `scripts/README.md` has valuable troubleshooting info. Decision is to **merge** `scripts/README.md` content into the root `README.md` and then delete the scripts one.

---

## Work Objectives

### Core Objective
Consolidate project documentation by eliminating exact duplicates and unifying the startup guides into a single authoritative README.

### Concrete Deliverables
- Single source of truth for API standards in `backend_ljy/API_STANDARD.md`
- Single source of truth for Frontend guides in `backend_ljy/FRONTEND_GUIDE.md`
- Unified root `README.md` that contains all script startup and troubleshooting information

### Definition of Done
- [ ] Root `API_STANDARD.md` does not exist
- [ ] Root `FRONTEND_GUIDE.md` does not exist
- [ ] `scripts/README.md` does not exist
- [ ] Root `README.md` contains the script usage and troubleshooting sections previously found in `scripts/README.md`

### Must NOT Have (Guardrails)
- Do NOT delete the `backend_ljy/` versions of `API_STANDARD.md` and `FRONTEND_GUIDE.md`
- Do NOT lose the "故障排查" (troubleshooting) and detailed script notes from `scripts/README.md` during the merge
- Do NOT modify files inside `.sisyphus/` or `docs/`

---

## Verification Strategy

> **ZERO HUMAN INTERVENTION** - ALL verification is agent-executed.

### QA Policy
Agent will verify file existence/non-existence via `ls` or `cat`, and check file contents using `grep` or `read` tools to confirm text merging.

---

## Execution Strategy

### Parallel Execution Waves

Wave 1 (Start Immediately - file deletions and merging):
├── Task 1: Delete root duplicate MD files [quick]
└── Task 2: Merge `scripts/README.md` into `README.md` and cleanup [writing]

Wave FINAL (After ALL tasks — parallel reviews, then user okay):
├── Task F1: Plan compliance audit (oracle)
└── Task F2: Scope fidelity check (deep)

---

## TODOs

- [ ] 1. Delete Root Duplicate MD Files

  **What to do**:
  - Delete `API_STANDARD.md` from the root directory.
  - Delete `FRONTEND_GUIDE.md` from the root directory.

  **Recommended Agent Profile**:
  - **Category**: `quick`
    - Reason: Simple file deletion operations.
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1
  - **Blocks**: None
  - **Blocked By**: None

  **Acceptance Criteria**:
  - [ ] `ls API_STANDARD.md` returns file not found or similar error.
  - [ ] `ls FRONTEND_GUIDE.md` returns file not found or similar error.
  - [ ] `ls backend_ljy/API_STANDARD.md` confirms file exists.
  - [ ] `ls backend_ljy/FRONTEND_GUIDE.md` confirms file exists.

  **QA Scenarios**:
  ```
  Scenario: Duplicate files are successfully removed
    Tool: Bash
    Preconditions: Root directory
    Steps:
      1. Execute `ls API_STANDARD.md FRONTEND_GUIDE.md`
    Expected Result: Command fails with "No such file or directory"
    Evidence: .sisyphus/evidence/task-1-duplicates-deleted.txt
    
  Scenario: Target subdirectory files are preserved
    Tool: Bash
    Preconditions: Root directory
    Steps:
      1. Execute `ls backend_ljy/API_STANDARD.md backend_ljy/FRONTEND_GUIDE.md`
    Expected Result: Both files are listed and exist
    Evidence: .sisyphus/evidence/task-1-subdirs-preserved.txt
  ```

- [ ] 2. Merge `scripts/README.md` into `README.md`

  **What to do**:
  - Read both `README.md` and `scripts/README.md`.
  - Extract the script usage, execution notes, and "故障排查" (troubleshooting) sections from `scripts/README.md`.
  - Inject these sections intelligently into the root `README.md`, likely under the "快速启动" or "启动指南" sections. Avoid duplicating the service addresses and Java requirements if they already exist in the root README.
  - Remove the reference to `scripts/README.md` from the directory tree text inside the root `README.md`.
  - Delete `scripts/README.md`.

  **Recommended Agent Profile**:
  - **Category**: `writing`
    - Reason: Requires reading, synthesizing, and formatting markdown text intelligently.
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1
  - **Blocks**: Final Verification
  - **Blocked By**: None

  **Acceptance Criteria**:
  - [ ] The root `README.md` contains the troubleshooting/故障排查 content.
  - [ ] The root `README.md` directory tree no longer points to `scripts/README.md` as a separate documentation file.
  - [ ] `scripts/README.md` has been deleted.

  **QA Scenarios**:
  ```
  Scenario: Content successfully merged and script README deleted
    Tool: Bash
    Preconditions: Merging completed
    Steps:
      1. Execute `cat README.md | grep -i "故障排查"`
      2. Execute `ls scripts/README.md`
    Expected Result: grep finds the troubleshooting section in README.md, and the ls command fails indicating scripts/README.md does not exist.
    Evidence: .sisyphus/evidence/task-2-merge-success.txt
  ```

---

## Final Verification Wave

- [ ] F1. **Plan Compliance Audit** — `oracle`
  Verify that the root duplicates and `scripts/README.md` are deleted, the `backend_ljy/` guides remain untouched, and the root `README.md` contains the merged troubleshooting data.
  Output: `Must Have [N/N] | Must NOT Have [N/N] | Tasks [N/N] | VERDICT: APPROVE/REJECT`

- [ ] F2. **Scope Fidelity Check** — `deep`
  Read git diff. Ensure ONLY the four specified files were modified/deleted (`API_STANDARD.md`, `FRONTEND_GUIDE.md`, `scripts/README.md`, `README.md`). Verify NO changes occurred in `.sisyphus/` or `docs/`.
  Output: `Tasks [N/N compliant] | Contamination [CLEAN/N issues] | Unaccounted [CLEAN/N files] | VERDICT`

---

## Commit Strategy

- **1**: `docs: consolidate markdown files, keep subdir duplicates, merge READMEs` - `README.md`, `API_STANDARD.md`, `FRONTEND_GUIDE.md`, `scripts/README.md`
