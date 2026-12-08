# W9-IT06: Shuffle, then See the Future

- **Owner:** Xiaoyi Wang
- **Test:** `integration.ShuffleSeeTheFutureIntegrationTests`
- **Related:** [ShuffleEffect BVA](../bva/ShuffleEffect.md),
  [SeeTheFutureEffect BVA](../bva/SeeTheFutureEffect.md) and the
  [GamePlayController BVA](../bva/GamePlayController.md)

Use the same game assembly as `MainApp`: real players, game state, deck and
`GamePlayController`, with the engine from `TurnEngineFactory`. A recording
view stands in for JavaFX. It records messages, previews and handoff screens,
and presses the ready button at once.

The deck keeps its own random source, so the test does not fix the shuffled
order. It reads the order after Shuffle and checks the later steps against it.

## Scenario: The preview matches the shuffled deck, and the draw takes its first card

- Given Ada (seat `0`) is current in `ACTIONS_ALLOWED` with one turn left.
- And Ada holds `[SHUFFLE, SEE_THE_FUTURE]`, Bo (seat `1`) holds `[ATTACK]`,
  the discard pile is empty, and the draw pile is `[TACOCAT, BEARD_CAT,
  CATTERMELON, HAIRY_POTATO_CAT, RAINBOW_RALPHING_CAT]` from top to bottom.
- When Ada plays Shuffle.
- Then the old preview is cleared (an empty list is shown), `shuffle.success`
  is shown, and the draw pile holds the same five cards. Ada's turn continues.
- When Ada plays See the Future.
- Then the preview shows the top three cards of the shuffled pile in order,
  and the pile order does not change. Ada's turn continues with two cards in
  the discard pile.
- When Ada draws.
- Then Ada receives the first previewed card, the pile is the other four cards
  in the same order, the computer is handed to Bo, and Bo is current in
  `ACTIONS_ALLOWED` with one turn left.

## Manual check

`GamePlayView` hides the preview when the current seat changes. JavaFX views
are checked by hand: after the draw above, Bo's screen shows no preview.

## Record after execution

Record the tested revision, the Gradle command and the PR in the Integration
Testing Plan (#62).
