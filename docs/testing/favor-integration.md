# W9-IT07: Favor

- **Owner:** Qingyang Xu
- **Test:** `integration.FavorIntegrationTests`
- **Related:** [FavorFlow BVA](../bva/FavorFlow.md), the Favor sections of the
  [TurnEngine](../bva/TurnEngine.md) and
  [GamePlayController](../bva/GamePlayController.md) BVA, and
  [card action contracts](../design/card-action-contracts.md#favor-actions)

Use the same game assembly as `MainApp`: real players, game state, deck and
`GamePlayController`, with the engine from `TurnEngineFactory`. A recording
view stands in for JavaFX. It answers the target chooser and the gift picker,
records messages and handoff screens, and presses the ready button at once.

## Scenario: Only a valid gift moves a card, and Ada's turn continues

- Given Ada (seat `0`) is current in `ACTIONS_ALLOWED` with one turn left.
- And Ada holds `[FAVOR, SKIP]`, Bo (seat `1`) holds `[ATTACK, TACOCAT]`,
  the discard pile is empty, and the draw pile is `[SHUFFLE, NOPE]` from top
  to bottom.
- When Ada plays Favor, chooses Bo, and Bo closes the gift picker.
- Then the Favor is discarded and the phase is `AWAITING_FAVOR_GIFT` with Bo
  as the pending target. The computer was handed to Bo, and the picker showed
  Bo's hand `[ATTACK, TACOCAT]`. No card moved.
- When Ada clicks a card and Bo closes the reopened picker.
- Then nothing is played and nothing moves.
- When Ada tries to draw and Bo picks hand index `2` (one past his last card).
- Then `draw.pending-action` and `play.invalid-hand-index` are shown. No card
  is drawn or moved, and the Favor is still pending.
- When Ada, who is not the target, submits a gift through `FavorActions`.
- Then the result is `REJECTED` with `INVALID_RESPONDER`, and nothing moves.
- When Ada draws again and Bo picks hand index `1`.
- Then `favor.gift-given` is shown (the controller shows it only for
  `CONTINUE_TURN`). Ada holds `[SKIP, TACOCAT]` and Bo holds `[ATTACK]`.
- And Ada is current in `ACTIONS_ALLOWED` with one turn left, and the
  computer was handed back to Ada. The draw pile is unchanged.
- When Ada then plays Skip, the turn passes to Bo.

## Record after execution

Record the tested revision, the Gradle command and the PR in the Integration
Testing Plan (#62). The opt-in `FavorJavaFxSmokeTests` covers the same flow in
the real JavaFX view.
