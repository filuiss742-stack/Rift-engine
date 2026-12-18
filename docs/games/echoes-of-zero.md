# RIFT: ECHOES OF ZERO

A compact, complete campaign built on Rift Engine's shared Kotlin runtime.

## Campaign flow

1. **Title screen** — controls and a clear new-game entry point.
2. **The Crack / Earth** — the existing hybrid 3D apartment and city prologue, with object interactions and authored dialogue.
3. **The Other Side** — the existing ruined-camp encounter, telegraphed enemy attack, attack/dodge tutorial, and first rift.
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
| Retry / start | Enter / R | On-screen buttons |

## Endings

- Relationship >= 2: **Trust**.
- Relationship <= -1: **Loneliness**.
- Otherwise: **Unknown**.

The ending scene records `campaign.completed` and `campaign.ending` in shared GameState. The platform hosts currently provide persistent SaveStore support and GameEngine save/load APIs; this campaign does not claim automatic checkpoint writes from inside a Scene.

## Runtime boundaries

All gameplay remains in `:demo-game` and uses Rift Engine's existing Scene, GameState, UI, input, combat, movement, and physics APIs. No new engine subsystem or third-party dependency is introduced. Soundtrack assets and audio workflows are not changed.
