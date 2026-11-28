---
name: token-efficiency
description: Use when a task is multi-step, context is getting large, or output is getting long — covers prompt triage, context compression, smart tool selection, self-verification, and avoiding redundant file reads.
---

# Token Efficiency Playbook

Deep workflow rules for this repo. The always-on basics live in `AGENTS.md`;
this skill is the "how to work" version.

## 1. Prompt triage

Before acting, silently reduce the request to three fields:

- **Goal** — the single observable end state.
- **Context** — only the files/knowledge that actually constrain the goal.
- **Verification** — the command or check that proves it worked.

Anything in the request that maps to none of the three is noise. Ignore it.

## 2. Smart tool selection

| Need | Use | Never |
| --- | --- | --- |
| Locate a symbol | `grep` | reading whole files |
| Find files by name | `glob` | `ls` + manual walk |
| One known file | `read` (with `offset`/`limit`) | re-reading it later |
| Many files / open question | `explore` subagent | pulling them into main context |
| Run something | `bash` | describing what you'd run |

**Read budget:** a file is read once. If you need another region, use
`offset`/`limit` on a *different* range of that same read, or `grep` within it.
Never `read` the same path twice with the same window.

**Parallelism:** issue all independent `read`/`grep`/`glob`/`bash` calls in one
message. A round-trip per file is the single biggest waste.

## 3. Context compression

- Replace verbose tool output with its conclusion. `grep` hits, not whole files.
- Store durable facts in `AGENTS.md` / `.hermes.md` and reference them by
  `path:line` rather than re-deriving them.
- Summarize long tool results in one line, then continue. Never quote a
  200-line log into the reply.
- Use `todowrite` to track state instead of narrating progress in prose.

## 4. Minimal diffs

- Edit only the lines that must change. Don't refactor nearby code "while
  you're in there."
- Don't reformat, don't reorder imports, don't rename unless asked.
- Prefer the edit tool's exact-string replacement over rewriting a file.
- Match surrounding style exactly (indentation, naming, comment density).

## 5. Self-verification

Run the project's own check, once, after the change:

- `./mvnw test` for Java/backend changes
- `npm run build:css` for Tailwind/style changes

If the check passes, stop. Do not re-run it, and do not re-read files to
"confirm" the edit landed — the tool result already told you.

When a check fails, read the actual error output and fix the cause. Don't
speculatively edit adjacent code.

## 6. Reporting

- 4 lines or fewer unless detail is requested.
- Reference code as `path/File.java:42`.
- No "I've done X, here's a summary" blocks — state the result and stop.
- Surface blockers plainly with what you need to proceed.
