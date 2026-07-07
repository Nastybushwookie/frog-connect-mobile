# AGENTS.md

This file provides guidance to AI agents working with this repository.

## Read Before Editing

Before editing any file in this repo:

1. Read this root AGENTS.md
2. Identify every file or folder you expect to touch
3. Walk from the repository root to each target path
4. Read every AGENTS.md found along each route
5. Use the nearest AGENTS.md as the local contract and parent docs for repo-wide rules
6. If docs conflict, the closer doc controls local work details

Do not rely on memory. Re-read the applicable AGENTS.md chain before editing.

## Update After Editing

Every meaningful change requires a DOX pass. Update this file when a change affects:
- purpose, scope, ownership, or responsibilities
- durable structure, contracts, workflows, or operating rules
- required inputs, outputs, permissions, constraints, side effects, or artifacts
- verification methods or quality standards

Update child docs when parent changes alter local rules. Remove stale or contradictory text immediately. Small edits that do not change behavior or contracts may leave docs unchanged, but the DOX pass still must happen.

## Child Doc Shape

When creating a child AGENTS.md for a new folder, use this section order:

1. **Purpose** — what this area does
2. **Ownership** — who owns it
3. **Local Contracts** — specific rules for this area
4. **Work Guidance** — how to work in this area
5. **Verification** — how to check your work
6. **Child DOX Index** — list of sub-areas (empty if none)

## Style

- Keep docs concise, current, and operational
- Document stable contracts, not diary entries
- Put broad rules in parent docs and concrete details in child docs
- Prefer direct bullets with explicit names
- Delete stale notes instead of explaining history

## Closeout

1. Re-check changed paths against the AGENTS.md chain
2. Update nearest owning docs and any affected parents or children
3. Remove stale or contradictory text
4. Run existing verification when relevant
5. Report any docs intentionally left unchanged and why

---

## Project Overview

FrogConnect2 is a Kotlin/Android game app. Players guide a mama frog through a grid to reach holes while avoiding obstacles.

## Architecture

### Key Components

| File | Purpose |
|------|---------|
| `MainActivity.kt` | Game screen, input handling, game loop |
| `FrogConnect2Application.kt` | Application entry point |
| `model/Frog.kt` | Frog state, position, movement logic |
| `model/GridState.kt` | Grid rendering, state management |
| `model/Hole.kt` | Hole placement, collision detection |
| `model/LevelConfig.kt` | Level definitions, progression |
| `model/Wall.kt` | Obstacle placement, collision |
| `repository/LevelRepository.kt` | Level data access |
| `utils/GameActions.kt` | Input/action mapping |
| `utils/LevelCompletionChecker.kt` | Win condition logic |
| `utils/Pathfinder.kt` | Pathfinding utility |

### Build

- Android Gradle (Kotlin DSL)
- Build command: `./gradlew assembleDebug` or `build-android-app.bat` (Windows)
- ProGuard rules in `app/proguard-rules.pro`

## Critical Invariants

1. **Grid-based gameplay** — All movement is on a discrete grid. Grid state must remain consistent.
2. **Frog movement rules** — Mama frog moves one cell at a time. Cannot move diagonally. Holes are targets.
3. **Level progression** — Levels are sequential. Each level has a defined layout in `LevelConfig`.
4. **Collision detection** — Walls block movement. Holes are collectible. Grid boundaries are hard limits.
5. **Android lifecycle** — Game state must survive configuration changes (screen rotation).

## Contributing

- Kotlin, Android SDK
- Grid-based game logic
- ProGuard rules must be updated when code is obfuscated
