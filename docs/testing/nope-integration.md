# W9-IT08: Nope

- **Owner:** Xiaoyi Wang
- **Test:** `integration.NopeIntegrationTests`
- **Related:** [NopeWindow BVA](../bva/NopeWindow.md), the Nope sections of
  the [GamePlayController BVA](../bva/GamePlayController.md) and the
  [card action contracts](../design/card-action-contracts.md)

Use the same game assembly as `MainApp`: real players, game state, deck and
`GamePlayController`, with the engine from `TurnEngineFactory`. A recording
view stands in for JavaFX. It answers the Nope question, the Favor target
chooser and the gift picker, records messages and handoff screens, and
presses the ready button at once. Scenario d uses the engine directly,
because the view only offers players who may answer.

The plan said "closing and reopening". In the game, closing the Nope question
counts as "Nobody" (see "Playing a Nope" in the README), so scenario c checks
that closing lets the card take effect.

In every scenario the draw pile is `[BEARD_CAT, CATTERMELON]` and does not
change.

## Scenario a: One Nope cancels Skip

- Given Ada (seat `0`) holds `[SKIP]` and Bo (seat `1`) holds
  `[NOPE, TACOCAT]`.
- When Ada plays Skip and Bo answers with a Nope.
- Then the question named Ada and Skip and listed seat `1` only once.
  `nope.cancelled` is shown and no handoff happens.
- And Ada is still current in `ACTIONS_ALLOWED` with one turn left. Bo holds
  `[TACOCAT]`, and the discard pile has two cards with Nope on top.

## Scenario b: Two Nopes restore Skip

- Given Ada holds `[SKIP, NOPE]` and Bo holds `[NOPE]`.
- When Ada plays Skip, Bo answers with a Nope, and Ada answers Bo's Nope.
- Then the second question named Bo and Nope and listed seat `0`.
  `nope.cancelled` is not shown.
- And Skip takes effect: the computer is handed to Bo, Bo is current, both
  hands are empty, and the discard pile has three cards with Nope on top.

## Scenario c: Closing the question counts as Nobody

- Given Ada holds `[SKIP]` and Bo holds `[NOPE]`.
- When Ada plays Skip and the question is closed.
- Then Skip takes effect: the computer is handed to Bo, and Bo is current.
- And Bo keeps the Nope, and the discard pile is `[SKIP]`.

## Scenario d: A wrong responder changes nothing

- Given Ada holds `[SKIP]`, Bo holds `[NOPE]` and Cy (seat `2`) holds
  `[NOPE]`.
- When Ada plays Skip, the window opens with the round `[1, 2]`.
- When Cy answers with a Nope before Bo.
- Then the result is `REJECTED` with `INVALID_RESPONDER`. Cy keeps the Nope,
  the round is still `[1, 2]`, and the discard pile is `[SKIP]`.
- When Bo and then Cy pass.
- Then Skip takes effect (`TURN_ENDED`), Bo is current, and both keep their
  Nopes.

## Scenario e: A Noped Favor does not ask for a gift

- Given Ada holds `[FAVOR]` and Bo holds `[NOPE, ATTACK]`.
- When Ada plays Favor, chooses Bo, and Bo answers with a Nope.
- Then the gift picker is never opened and `nope.cancelled` is shown.
- And Ada is still current in `ACTIONS_ALLOWED` with one turn left. Bo holds
  `[ATTACK]`, and the discard pile has two cards with Nope on top.

## Record after execution

Record the tested revision, the Gradle command and the PR in the Integration
Testing Plan (#62). The opt-in `NopeJavaFxSmokeTests` covers the question in
the real JavaFX view.
