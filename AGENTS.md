# Repository Guidelines

## Project Structure & Module Organization
This repo is a course workspace with two active apps and supporting materials. Use `backend/` for the Spring Boot service (`src/main/java`, `src/test/java`), `frontend/` for the Next.js UI (`src/app`), and `ag-ui/` for the checked-in AG-UI submodule and SDK sources. Keep setup automation in `scripts/`, reference docs in `docs/`, prompts in `prompts/`, and training samples in `exercises/` and `materials/`.

## Build, Test, and Development Commands
Run commands from the relevant module unless noted otherwise.

- `powershell -File .\scripts\run-copilot-template.ps1`: full local bootstrap on Windows.
- `bash ./scripts/run-copilot-template.sh`: full local bootstrap on Bash-compatible shells.
- `cd backend && .\mvnw.cmd test`: run backend tests.
- `cd backend && .\mvnw.cmd spring-boot:run`: start the backend locally.
- `cd frontend && npm run dev`: start the UI on `http://localhost:3000`.
- `cd frontend && npm run build`: production build check.
- `cd frontend && npm run lint`: run Next.js ESLint rules.

## Coding Style & Naming Conventions
Follow the existing style in each module. Java uses Java 21, 4-space indentation, `PascalCase` class names, and `camelCase` methods and fields. Place Spring config in `config` packages and AG-UI integration code under `agui`. Frontend code is TypeScript with strict mode enabled; use `PascalCase` for React components, `camelCase` for helpers, and keep route handlers under `src/app/api/.../route.ts`. Respect the existing ESLint config in `frontend/eslint.config.mjs`.

## Testing Guidelines
Backend tests use Spring Boot Test with Maven Surefire. Add tests under `backend/src/test/java` and name them `*Tests.java`. The frontend currently relies on linting and build validation; at minimum run `npm run lint` and `npm run build` before opening a PR. When adding non-trivial frontend logic, add a focused test setup in the same area rather than expanding unrelated files.

## Definition of Done
Before an agent marks any task fragment as complete, it must verify the changed area in small, granular steps. For each such step:

- for every new feature, use TDD: start from tests based on the specification if they do not already exist, and only then implement the feature, regardless of whether the work is in `backend` or `frontend`,
- linting passes with no errors,
- the affected application part builds and starts correctly (`backend`, `frontend`, or both, depending on the change),
- all relevant tests pass,
- there are no remaining errors, warnings, or similar issues,
- only after meeting those criteria may the agent create a commit and treat that step as finished.

Prefer small, traceable commits so every step leaves the application in a working state and the Git history is easy to review and revert.

## Commit & Pull Request Guidelines
Recent history uses short, imperative commit subjects such as `Fix local setup and start scripts` and `Use community AG-UI SDK in backend`. Keep commits scoped to one change and commit often. PRs should include a short summary, linked issue or exercise if applicable, verification steps, and screenshots for UI changes. Note any `.env`, Docker, or submodule steps reviewers must repeat.

## Security & Configuration Tips
Do not commit secrets. Copy `.env.example` to `.env` for local setup, keep API keys local, and document new variables in `.env.example` and `README.md`. Treat `ag-ui/` as an upstream submodule: avoid ad hoc edits there unless the task explicitly targets the SDK.
