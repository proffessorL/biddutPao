# Biddut Pao P2P Energy Project

## Build & Test Commands
- Run tests: `./mvnw test`
- Build CSS: `npm run build:css` (or `./mvnw -Ptailwind test`)
- Run app: `./mvnw spring-boot:run`

## Project Structure
- Spring Boot backend: `src/main/java/com/biddutpao/biddutpao/`
- Controller routing: `PageController.java`
- Frontend screens (Thymeleaf): `src/main/resources/templates/screens/`
- Static assets (CSS/JS): `src/main/resources/static/`
- Tests: `src/test/java/com/biddutpao/biddutpao/web/PageControllerTest.java`

## Agent Workflow & Token Efficiency
- **Agent Performance Framework**: Follows reasoning & planning, smart tool selection, context compression, self-verification, and workflow automation.
- **Prompt Triage**: Distill complex prompts into Goal, Context, and Verification internally.
- **Externalized Memory**: Reference project specs and docs directly.
- **Direct Error Piping**: Paste raw error logs and stack traces without summarizing.
- **Tool-First Execution**: Inspect files and run tests via tools immediately instead of planning.
- **Minimal Diffs**: Use precise patches and avoid redundant file reads.
