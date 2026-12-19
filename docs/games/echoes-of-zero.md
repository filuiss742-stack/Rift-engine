# RIFT: ECHOES OF ZERO

A compact, complete campaign built on Rift Engine's shared Kotlin runtime.

## Campaign flow

1. **Title screen** — controls and a clear new-game entry point.
2. **The Crack / Earth** — the existing hybrid 3D apartment and city prologue, with object interactions and authored dialogue.
3. **The Other Side** — the ruined-camp encounter, attack/dodge tutorial, enemy telegraphs, player health, incoming damage, defeat state, retry, and the first rift.
4. **The Trial** — a top-down boss encounter against the golem. At half health it enters an enraged second phase with faster, wider, harder strikes. The NPC conversation changes the relationship route.
5. **The Dungeon** — a side-view traversal sequence with physics, blockers, a jump, and an exit.
6. **Epilogue** — a complete route-dependent ending based on the player's choice.

## Controls

| Action | Keyboard | Android |
|---|---|---|
| Move | WASD / arrows | Virtual joystick |
| Interact / dialogue | E / Enter | USE button |
| Attack | Space | ATTACK / HIT |
| Dodge | Shift | DODGE |
| Skill | Q | SKILL |
| Jump | Space / W / Up | JUMP |
| Pause / settings | Esc | Pause button |
| Retry / start | Enter / R | On-screen buttons |

## Endings

- Relationship >= 2: **Trust**.
- Relationship <= -1: **Loneliness**.
- Otherwise: **Unknown**.

All touch controls are updated by the scene loop on Android; the title screen's New Game/Continue buttons and ending actions are tappable, not keyboard-only. The title screen offers Continue when a saved campaign exists. Every gameplay scene has a pause overlay with resume, return-to-title, control reference, and a persistent difficulty setting (Story, Normal, Hard). The prologue stores its current stage and completed morning/street objectives after each interaction, so Continue restores the apartment or street task list instead of restarting the chapter. Entering the fantasy camp is a checkpoint; resuming there restarts the encounter from its beginning. The relationship choice, golem defeat, dungeon transition, and ending are also checkpointed. The ruined-camp fight is replayed from its start after a defeat or app restart; incoming strikes deal damage only if the player remains in range and is not dodging. The completed prologue checkpoint also restores the hand-off screen, so Continue does not send the player back to the apartment. Continue resumes the saved chapter; an interrupted boss fight restarts from the trial checkpoint, and an interrupted dungeon traversal restarts at the dungeon entrance. Checkpoints store shared primitive GameState, not exact actor positions or transient combat timers. Persistence across app restarts depends on the platform host's persistent SaveStore.

## Runtime boundaries

All gameplay remains in `:demo-game` and uses Rift Engine's existing Scene, GameState, UI, input, combat, movement, and physics APIs. No new engine subsystem or third-party dependency is introduced. Soundtrack assets and audio workflows are not changed.
