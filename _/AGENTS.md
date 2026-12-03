# Biddut Pao — Agent Instructions

Spring Boot + Thymeleaf P2P energy app. Full notes: `.hermes.md`.

## Commands
- Tests: `./mvnw test`
- CSS build: `npm run build:css`
- Run app: `./mvnw spring-boot:run`

## Layout
- Backend: `src/main/java/com/biddutpao/biddutpao/`
- Screens: `src/main/resources/templates/screens/`
- Static: `src/main/resources/static/`
- Tests: `src/test/java/com/biddutpao/biddutpao/web/PageControllerTest.java`

## Efficiency rules (always on)
1. **Never re-read a file you already read this session** unless it was edited
   in between or you need a different range. Use `offset`/`limit` for a
   specific region instead of re-reading the whole file.
2. **Batch independent tool calls in a single message** (parallel read/grep/glob)
   instead of one round-trip at a time.
3. **Prefer grep/glob over reading whole files** when you only need to locate
   something.
4. **Delegate broad exploration to the `explore`/`explorer` subagent** rather
   than pulling many files into your own context.
5. **Never re-read `pom.xml`, `package.json`, or a config file** just to
   confirm a value you already saw.
6. **Minimal diffs** — precise patches, never rewrite a whole file when a
   few lines change.
7. **Tool-first** — inspect and run instead of planning out loud.
8. **No redundant verification** — trust a passing test/build; don't re-run
   it unless the code changed since.
9. **Paste raw errors** — don't summarize stack traces before piping them in.
10. **Reference docs instead of restating them** — point at the file/line.

## Output rules
- Keep replies short. No preamble, no postamble summary of what you just did.
- Cite code as `path/File.java:42`.
- Report errors plainly; don't lecture.

## Deeper playbooks
Load the `token-efficiency` skill for context compression, prompt triage, and
self-verification workflows.
