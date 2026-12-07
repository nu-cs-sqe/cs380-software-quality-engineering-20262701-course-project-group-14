# W9-IT01 and W9-IT09: Turn Order After an Elimination

- **Owner:** Xiaoyi Wang
- **Test class:** `src/test/java/integration/TurnOrderIntegrationTests.java`
- **Related:** [Integration Testing Plan (#62)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/issues/62),
  [End-game scenarios](../bva/EndGameScenarios.md)

Both scenarios use the same assembly as `MainApp`: real players, game state,
deck and `GamePlayController`, with the engine from `TurnEngineFactory` and
the real `ExplodingKittenResolver`. A recording view stands in for the JavaFX
screen. It triggers draws and plays through the registered callbacks and
records messages, snapshots and handoff screens. No player holds a Defuse, so
drawing an Exploding Kitten always eliminates the player.

## W9-IT01 — The eliminated player is skipped and turns wrap around

- Given three players: Ada holds `[SKIP]`, Bo holds `[ATTACK]` and Cy holds
  `[SKIP]`. Ada is current.
- And the deck is `[TACOCAT, EXPLODING_KITTEN, CATTERMELON, BEARD_CAT,
  HAIRY_POTATO_CAT]` from top to bottom.
- When the current player draws five times.
- Then the draws give: Ada `TACOCAT`, Bo the Kitten (eliminated), Cy
  `CATTERMELON`, Ada `BEARD_CAT`, Cy `HAIRY_POTATO_CAT`.
- And the handoff screens name Bo, Cy, Ada, Cy, Ada in that order: after Bo
  is eliminated, Ada's turn passes straight to Cy, and Cy's turn wraps to Ada.
- And Bo's `ATTACK` and the Kitten are in the discard pile, Bo's hand is
  empty, two players are alive, and the game is still in `ACTIONS_ALLOWED`.

## W9-IT09 — After an attacked player explodes, the next player gets one turn

- Given three players: Ada holds `[ATTACK]`, Bo holds `[SKIP]` and Cy holds
  `[SKIP]`. Ada is current.
- And the deck is `[EXPLODING_KITTEN, TACOCAT, CATTERMELON]` from top to
  bottom.
- When Ada plays Attack.
- Then the handoff screen names Bo, and Bo has two turns to take.
- When Bo draws the Kitten.
- Then Bo is eliminated, the remaining Attack turn is dropped, and Cy becomes
  current with one turn in `ACTIONS_ALLOWED`.
- When Cy draws `TACOCAT`.
- Then the turn passes to Ada after that one normal turn; the handoff screens
  named Bo, Cy, Ada.
- And Ada's Attack, Bo's `SKIP` and the Kitten are in the discard pile, and
  `CATTERMELON` is the only card left in the deck.
