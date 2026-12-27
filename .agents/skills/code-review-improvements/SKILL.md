---
name: code-review-improvements
description: >-
  Audits existing code and implementations to list actionable recommendations for changes,
  improvements, and simplifications—explaining why each change is needed and explicitly
  flagging overly complex or unnecessary code to remove. Use this skill when the user wants
  a project review, refactoring ideas, complexity reduction, or improvement suggestions
  without modifying code automatically.
---

# Code Review & Simplification Recommendations

Inspect the project's current code and implementations and produce a clear, prioritized list
of recommended changes and improvements. **Do not edit code** unless the user explicitly asks
you to apply specific items after reviewing your findings.

## Core Principles

1. **Report only — do not modify files**: This is a read-only audit. Present recommendations
   first so the user can decide what to change.
2. **Explain *why* every change is needed**: Never list a bare suggestion. State the concrete
   problem (bug risk, maintenance burden, readability, performance, security, or unnecessary
   complexity) and the benefit of changing it.
3. **Aggressively target unnecessary complexity**: Explicitly suggest **removing** or
   **simplifying** anything that adds complexity without clear value—over-engineered
   abstractions, redundant layers, dead code, speculative flexibility, or deeply nested logic.
4. **Stay grounded in the actual code**: Only flag issues you verified by reading the files.
   Avoid generic style nitpicks or rewrites that introduce more complexity than they remove.
5. **Respect project conventions**: Check `AGENTS.md`, `BRIEF.md`, `README.md`, and config
   files so recommendations fit the repository's stack and design goals.

## Workflow

### 1. Map the Project

Quickly inspect the repository layout, build/dependency manifests, entry points, and core
feature modules. Identify the language(s), framework(s), and main architectural layers.

### 2. Inspect Implementations

Review the source files across these lenses:

- **Complexity & Removal Candidates (highest priority):**
  - Unused / dead code, obsolete flags, orphaned files, unused dependencies or config keys.
  - Over-engineered abstractions (single-implementation interfaces, needless factories/builders,
    pass-through wrappers, premature generalization).
  - Deeply nested conditionals, long functions/methods, bloated classes doing too many things.
  - Duplicated logic that can be collapsed into one clear helper—or boilerplate replaceable by
    standard library / framework features.
- **Correctness & Edge Cases:**
  - Subtle bugs, incorrect null/undefined handling, swallowed exceptions, missing boundary
    checks, or inconsistent state transitions.
- **Architecture & Maintainability:**
  - Tight coupling, circular dependencies, leaky abstractions, misplaced responsibilities,
    unclear naming, or brittle hardcoded values/magic numbers.
- **Performance & Reliability:**
  - Obvious inefficiencies (e.g., N+1 queries, repeated expensive work in loops, unbounded
    queries), missing resource cleanup, or missing timeouts/error handling on I/O boundaries.
- **Security & Safety:**
  - Missing input validation, unsafe deserialization/queries, sensitive data in logs, or
    overly permissive defaults.

### 3. Present All Recommendations Clearly

Group findings by priority so the user can scan the biggest wins first:

- **High — Simplify / Remove or Fix Risk**: Highest-complexity code to remove/simplify, bugs,
  or security/reliability issues.
- **Medium — Improve Design & Maintainability**: Meaningful refactors, coupling reductions,
  duplication cleanup, or edge-case hardening.
- **Low — Minor Polish**: Small clarity improvements worth considering later.

Use this format for every item:

```markdown
### <Number>. <Short Action Title> (`Remove` | `Simplify` | `Fix` | `Improve`)
- **Where:** `path/to/file.ext` (symbol or line range)
- **Recommendation:** Concrete description of what to change, simplify, or remove.
- **Why:** Clear explanation of the problem today and what improves after the change.
- **Suggested direction:** Brief before/after summary or minimal code sketch (when helpful).
```

### 4. Finish with a Quick Summary

End with a concise summary table listing each recommendation, its category (`Remove`,
`Simplify`, `Fix`, `Improve`), and priority (`High`, `Medium`, `Low`), then ask the user
which items they want applied.
