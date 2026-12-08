# GamePlayController BVA

## Constructor under test: `GamePlayController(TurnActions actions, GamePlayViewPort view)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-01 | No controller exists. | `actions = null`; valid view | Throws `NullPointerException` with `"Turn actions must not be null."`. | :white_check_mark: |
| GPC-02 | No controller exists. | Valid actions; `view = null` | Throws `NullPointerException` with `"Game play view must not be null."`. | :white_check_mark: |

## Method under test: `initialize()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-03 | Actions expose a current snapshot. | None | Requests one snapshot and renders that exact snapshot once. | :white_check_mark: |

## Method under test: `handleDraw()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-04 | `draw()` returns `NORMAL_CARD_DRAWN`. | None | Shows `draw.normal-card` and renders the latest snapshot. | :white_check_mark: |
| GPC-05 | `draw()` returns `EMPTY_DECK`. | None | Shows `draw.empty-deck` and renders the unchanged snapshot. | :white_check_mark: |
| GPC-06 | `draw()` returns `REJECTED_PENDING_DEFUSE`. | None | Shows `draw.pending-defuse` and renders the unchanged snapshot. | :white_check_mark: |
| GPC-07 | `draw()` returns `PLAYER_ELIMINATED`. | None | Shows `draw.player-eliminated` and renders the latest snapshot. | :white_check_mark: |
| GPC-08 | `draw()` returns `DEFUSE_POSITION_REQUIRED`; position request is cancelled. | None | Shows `draw.defuse-position-required`, renders, requests range `0..deckSize`, and does not call `resolveDefuse`. | :white_check_mark: |
| GPC-09 | `draw()` returns `DEFUSE_POSITION_REQUIRED`; a position is supplied. | None | Requests range `0..deckSize` and delegates the supplied position to `resolveDefuse`. | :white_check_mark: |

## Method under test: `handlePlayCard(int handIndex)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-10 | The current card is neither See the Future, Time Reversal nor Shuffle; `playCard` returns `CONTINUE_TURN` without revealed cards. | Valid index | Delegates the exact index, does not show future cards, and renders the latest snapshot. | :white_check_mark: |
| GPC-STF-01 | The current hand contains See the Future; the deck is empty and `playCard` returns `CONTINUE_TURN` without revealed cards. | The See the Future hand index | Shows `draw.empty-deck`, does not show future cards, and renders the latest snapshot. | :white_check_mark: |
| GPC-TR-01 | The current hand contains Time Reversal; the deck is empty and `playCard` returns `CONTINUE_TURN` without revealed cards. | The Time Reversal hand index | Shows `draw.empty-deck`, does not show future cards, and renders the latest snapshot. | :white_check_mark: |
| GPC-TR-02 | Ada holds Time Reversal; Bo holds Nope. The deck is `[SHUFFLE, FAVOR, ATTACK, SKIP]`. | Ada plays Time Reversal; Bo plays Nope. | Shows the cancellation message, reveals no cards, and renders Ada as the current player. | :white_check_mark: |
| GPC-TR-03 | Ada holds Time Reversal and Nope; Bo holds Nope. The deck is `[SHUFFLE, FAVOR, ATTACK, SKIP]`. | Ada plays Time Reversal; Bo plays Nope; Ada plays Nope. | After both Nope responses, reveals `[ATTACK, FAVOR, SHUFFLE]` and renders Ada as the current player. | :white_check_mark: |
| GPC-SH-01 | A See the Future preview is visible; the current player holds Shuffle. | Play Shuffle successfully. | Clears the previous preview, shows `shuffle.success`, and renders the latest snapshot. | :white_check_mark: |
| GPC-SH-02 | A See the Future preview is visible; the current player holds Shuffle. | Shuffle is rejected. | Does not clear the previous preview; shows the appropriate failure message and renders. | :white_check_mark: |
| GPC-SH-03 | A See the Future preview is visible; the current player holds Shuffle. | Shuffle is cancelled by Nope. | Does not clear the previous preview and renders the latest snapshot. | :white_check_mark: |
| GPC-SH-04 | Player 1 has viewed the top cards and holds Shuffle; Player 2 holds Nope. | Player 1 plays Shuffle and Player 2 plays Nope. | Shows the Nope cancellation message and keeps the previous preview; Shuffle does not succeed. | :white_check_mark: |
| GPC-11 | `playCard` returns `CONTINUE_TURN` with revealed cards. | Valid index | Shows the revealed cards in order and renders the latest snapshot. | :white_check_mark: |
| GPC-12 | `playCard` returns `TURN_ENDED`. | Valid index | Renders the latest snapshot without showing a failure message. | :white_check_mark: |
| GPC-13 | `playCard` rejects with `INVALID_HAND_INDEX`. | Any index | Shows `play.invalid-hand-index` and renders. | :white_check_mark: |
| GPC-14 | `playCard` rejects with `CARD_NOT_PLAYABLE`. | Valid index | Shows `play.card-not-playable` and renders. | :white_check_mark: |
| GPC-15 | `playCard` rejects with `PRECONDITION_NOT_MET`. | Valid index | Shows `play.precondition-not-met` and renders. | :white_check_mark: |
| GPC-16 | `playCard` rejects with `DEFUSE_RESOLUTION_REQUIRED`. | Any index | Shows `play.defuse-required` and renders. | :white_check_mark: |

## Method under test: `handleChooseDefusePosition()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-17 | Snapshot deck size is `n`; position request is cancelled. | `OptionalInt.empty()` | Requests range `0..n`; does not call `resolveDefuse`, show a result message, or render. | :white_check_mark: |
| GPC-18 | Position is supplied; `resolveDefuse` returns `DEFUSED`. | A position in range | Shows `defuse.success` and renders the latest snapshot. | :white_check_mark: |
| GPC-19 | Position is supplied; result is `INVALID_POSITION`. | Any position | Shows `defuse.invalid-position` and renders the still-waiting snapshot. | :white_check_mark: |
| GPC-20 | Position is supplied; result is `NOT_AWAITING_DEFUSE`. | Any position | Shows `defuse.not-awaiting` and renders. | :white_check_mark: |
| GPC-21 | Position is supplied; result is `DEFUSE_NOT_FOUND`. | Any position | Shows `defuse.not-found` and renders. | :white_check_mark: |

## initialize() event bindings

### GPC-22 — Draw event

- Methods under test: initialize() and its registered draw callback.
- Implemented: :white_check_mark:
- State: Valid actions and view exist. The actions return a snapshot and a normal-draw result.
- Input: Initialize the controller, then trigger the view's draw event.
- Expected: draw() is called once, the normal-draw message appears, and the returned snapshot is rendered. Total render count is 2, including initialization.

### GPC-23 — Play-card event

- Methods under test: initialize() and its registered play callback.
- Implemented: :white_check_mark:
- State: Valid actions and view exist. The actions accept hand index 0 and return a continuing result.
- Input: Initialize the controller, then trigger the view's play event with index 0.
- Expected: playCard(0) is called once and the snapshot is rendered. Total render count is 2.

### GPC-24 — Defuse-position event

- Methods under test: initialize() and its registered position callback.
- Implemented: :white_check_mark:
- State: Valid actions and view exist. The snapshot has 4 cards in the deck. The view selects position 2 and the actions return DEFUSED.
- Input: Initialize the controller, then trigger the view's position-selection event.
- Expected: The view is asked for a position in [0, 4], resolveDefuse(2) is called once, the success message appears, and the snapshot is rendered. Total render count is 2.

## Method under test: `handlePlayCard(int handIndex)` for Cat Card selection

These cases use the proposed Week 9 view and command interfaces. The controller
collects selections and presents results. The engine validates each submitted
command and applies all game rules. Use a hand-written view adapter and exercise
the public controller entry. Each cancellation case starts with a fresh fixture.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-CAT-01 | The current hand is `[TACOCAT, SKIP, TACOCAT, BEARD_CAT]`. | Click hand index `0`. | The view starts an inline selection with original index `2` as its only candidate. | :white_check_mark: |
| GPC-CAT-02 | A matching second card is available. | Click the first card and cancel the inline selection. | Neither the target chooser nor a play entry is invoked. | :white_check_mark: |
| GPC-CAT-03 | Seat `0` is current, seat `1` is eliminated, seat `2` is active with an empty hand, and seat `3` is active with cards. | Select the second matching card. | The target chooser receives only seat `3` and receives no private card identities. | :white_check_mark: |
| GPC-CAT-04 | A second card and an eligible target are available. | Choose the second card and close the target chooser. | No play command or legacy single-card play is submitted. | :white_check_mark: |
| GPC-CAT-05 | Hand indices `0` and `2` match. Eligible targets are seats `2` and `3`, in that order. | Click `0`, choose `2`, then select seat `3` from the target chooser. | Submits `PlayCommand.pair(0, 2, 3)` exactly once and renders the latest snapshot when the result is `CONTINUE_TURN`. | :white_check_mark: |
| GPC-CAT-06 | A submitted pair is rejected with `INVALID_TARGET`. | Confirm both choices. | Shows localized rejection feedback, renders the latest snapshot, and submits no replacement command. | :white_check_mark: |
| GPC-CAT-07 | The legacy play entry rejects a single Cat Card with `INVALID_SELECTION`. | Click hand index `0` before the pair chooser is connected. | Shows the existing `play.card-not-playable` message and renders the latest snapshot. | :white_check_mark: |
| GPC-CAT-08 | The selected target's hand empties before submission and the engine returns `TARGET_HAND_EMPTY`. | Confirm the original choices. | Shows the existing rejection feedback, renders the latest snapshot, and submits once. | :white_check_mark: |
| GPC-CAT-09 | A second Cat Card matches and all other active players are empty-handed. | Choose the second card. | Shows the existing rejection feedback without opening a target chooser or submitting a play. | :white_check_mark: |
| GPC-CAT-10 | The current hand is `[TACOCAT, SKIP, TACOCAT, BEARD_CAT]` and the pair chooser is connected. | Click hand index `4` (one past the last card). | Does not open the pair chooser; submits the single-card play with index `4` and shows `play.invalid-hand-index`. | :white_check_mark: |
| GPC-CAT-11 | The current hand is `[TACOCAT, SKIP, TACOCAT, BEARD_CAT]` and the pair chooser is connected. | Click hand index `3` (`BEARD_CAT` has no match). | Does not open the pair chooser; submits the single-card play, which the engine rejects with `INVALID_SELECTION`, and shows `play.card-not-playable`. | :white_check_mark: |
| GPC-CAT-12 | Seat `0` is current and seat `1` is the only eligible target. | Choose the second card, then return seat `0` from the target chooser. | Submits no play command and renders nothing, because seat `0` was not offered. | :white_check_mark: |
| GPC-CAT-13 | The pair chooser is connected, but the turn actions do not accept play commands. | Click hand index `0` (`TACOCAT` with a match). | Does not open the pair chooser; submits the single-card play and shows `play.card-not-playable`. | :white_check_mark: |
| GPC-CAT-14 | The current hand is `[TACOCAT, SKIP, TACOCAT, BEARD_CAT]` and the pair chooser is connected. | Click hand index `-1`. | Does not open the pair chooser; submits the single-card play with index `-1` and shows `play.invalid-hand-index`. | :white_check_mark: |
| GPC-CAT-15 | The current hand is `[TACOCAT, SKIP, TACOCAT, BEARD_CAT]` and the pair chooser is connected. | Click hand index `1` (`SKIP`). | Does not open the pair chooser; submits the single-card play with index `1`. | :white_check_mark: |
| GPC-CAT-16 | The current hand is `[TACOCAT, SKIP, TACOCAT, BEARD_CAT]`; only index `2` matches. | Click index `0`, then return index `1` from the second-card selection. | Opens no target chooser and submits no play, because index `1` was not offered. | :white_check_mark: |

Use the same interaction for all five Cat Card types. Cover the production
assembly and all five types in [W9-IT05](../testing/cat-pair-integration.md).

## Method under test: `handlePlayCard(int handIndex)` for Sniff Test

The controller reads the clicked card type from the snapshot taken before the
play. Sniff Test reveals one card, but a Kitten that was sniffed has already
moved to the bottom, so the "top of the deck" preview must not show it.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-SN-01 | The current hand is `[SNIFF_TEST]`; `playCard` returns `CONTINUE_TURN` revealing `[EXPLODING_KITTEN]`. | Click hand index `0`. | Shows `sniff.kitten-moved`, does not show the top-card preview, and renders the latest snapshot. | :white_check_mark: |
| GPC-SN-02 | The current hand is `[SNIFF_TEST]`; `playCard` returns `CONTINUE_TURN` revealing `[SKIP]`. | Click hand index `0`. | Shows the top-card preview `[SKIP]` and `sniff.safe`, and renders the latest snapshot. | :white_check_mark: |
| GPC-SN-03 | The current hand is `[SNIFF_TEST]`; `playCard` rejects with `PRECONDITION_NOT_MET`. | Click hand index `0`. | Shows only `play.precondition-not-met`, no preview, and renders. | :white_check_mark: |
| GPC-SN-04 | The current hand is `[SEE_THE_FUTURE]`; one card is left and `playCard` returns `CONTINUE_TURN` revealing `[EXPLODING_KITTEN]`. | Click hand index `0`. | Shows the preview `[EXPLODING_KITTEN]` as before and no Sniff Test message. | :white_check_mark: |
| GPC-SN-05 | The current hand is `[SNIFF_TEST]` (size `1`); `playCard` rejects with `INVALID_HAND_INDEX`. | Click hand index `1`, equal to the hand size. | Does not read past the hand; shows only `play.invalid-hand-index` and renders. | :white_check_mark: |

## Method under test: `handlePlayCard(int handIndex)` for Cat Tax

Cat Tax has no choices: the engine picks the player who pays and the card.
The controller reads the clicked card type from the snapshot taken before the
play, so it can explain a successful tax or why no one can pay.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-CT-01 | The current hand is `[CAT_TAX]`; `playCard` returns `CONTINUE_TURN` reporting the collected `[DEFUSE]`. | Click hand index `0`. | Shows `cattax.collected`, shows no preview, and renders the latest snapshot. | :white_check_mark: |
| GPC-CT-02 | The current hand is `[CAT_TAX]`; `playCard` rejects with `PRECONDITION_NOT_MET`. | Click hand index `0`. | Shows `cattax.no-payer` instead of the generic precondition message, and renders. | :white_check_mark: |
| GPC-CT-03 | The current hand is `[CAT_TAX]`; `playCard` rejects with `GAME_OVER`. | Click hand index `0`. | Shows the usual failure message `game.over`, and renders. | :white_check_mark: |
| GPC-CT-04 | The current hand is `[CAT_TAX]` (size `1`); `playCard` rejects with `INVALID_HAND_INDEX`. | Click hand index `1`, equal to the hand size. | Does not read past the hand; shows only `play.invalid-hand-index` and renders. | :white_check_mark: |

## Gameplay events after a winner is declared

Controller unit tests cover these cases with a recording view and a real turn
engine whose last opponent has exploded.

| ID | Method under test | State and input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-GO-01 | `handleDraw()` | The game has ended and a draw event reaches the controller. | Refreshes the terminal snapshot and preserves the winner message. | :white_check_mark: |
| GPC-GO-02 | `handlePlayCard(int)` | The game has ended and a click on a Cat Card with a matching pair reaches the controller. | Does not open the pair chooser; refreshes the terminal snapshot and preserves the winner message. | :white_check_mark: |
| GPC-GO-03 | `setOnReturnToSetup(Runnable)`, `handleReturnToSetup()` | The terminal view displays the winner. Register the setup callback, initialize the controller and click the return button. | Runs the callback and returns to a fresh setup screen, preserving the old game. | :white_check_mark: |
| GPC-GO-04 | `handleReturnToSetup()` | A game is still in progress. A return event reaches the controller. | Leaves the active game in place. | :white_check_mark: |
| GPC-GO-05 | `setOnReturnToSetup(Runnable)` | A controller exists. Supply `null`. | Throws `NullPointerException`. | :white_check_mark: |
| GPC-GO-06 | `handleReturnToSetup()` | The game has ended and no setup callback was registered. A return event reaches the controller. | Does nothing: no exception, render or message. | :white_check_mark: |

The JavaFX smoke test continues GPC-GO-03 by entering `2` on the setup screen
and starting a new game. It verifies that the same window shows eight starting
cards and enables drawing. The finished game's state is preserved.

## Handoff between players (`handleDraw()`, `handlePlayCard(int)`, `handleChooseDefusePosition()`)

All players share one screen. When an action passes the turn to another player,
a view that implements `HandoffViewPort` first renders the new snapshot and then
shows the handoff screen with the next player's name, so the next hand stays
hidden until that player is ready. The turn counts as passed when the current
seat changes and the game is not over. These cases use the real turn engine from
`TurnEngineFactory` with fixed decks; players are Ada, Bo and (when present) Cy.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-HO-01 | Two players; Ada is current; the deck top is Tacocat. | Draw. | Renders Bo's turn, then shows the handoff screen once for `Bo`. | :white_check_mark: |
| GPC-HO-02 | Two players; Ada holds Skip. | Play Skip. | Shows the handoff screen once for `Bo` after rendering. | :white_check_mark: |
| GPC-HO-03 | Two players; Ada holds Skip. | Play hand index `1` (equal to the hand size). | Rejects the play; Ada stays current; no handoff screen. | :white_check_mark: |
| GPC-HO-04 | Two players; Ada holds Attack; the deck holds two safe cards. | Play Attack, then Bo draws once. | One handoff screen for `Bo` after Attack; Bo's first draw keeps Bo current (one more turn), so no second handoff. | :white_check_mark: |
| GPC-HO-05 | Two players; Ada holds a Defuse; the deck top is an Exploding Kitten. | Draw, then choose position `0`. | No handoff while the position is requested (Ada is still current); after the Defuse, one handoff screen for `Bo`. | :white_check_mark: |
| GPC-HO-06 | Three players; Ada holds no Defuse; the deck top is an Exploding Kitten. | Draw. | Ada is eliminated; one handoff screen for `Bo`, the next living player. | :white_check_mark: |
| GPC-HO-07 | Two players; Ada holds no Defuse; the deck top is an Exploding Kitten. | Draw. | The game is over (Bo wins); no handoff screen. | :white_check_mark: |

`HandoffJavaFxSmokeTests` checks the real view: after a draw passes the turn, the
handoff screen covers the table and the next player's table stays hidden until
the ready button is pressed.

## Favor (`handlePlayCard(int)`, `handleDraw()`)

A view that implements `FavorViewPort` lets the current player choose a
target, and lets the target choose which card to give. Before the gift
picker opens, the handoff screen passes the computer to the target; after a
valid gift it passes the computer back. Closing a chooser plays or gives
nothing. GPC-FV-01 to GPC-FV-09 use the real turn engine from
`TurnEngineFactory`; players are Ada, Bo and (when present) Cy, and Ada is
current. GPC-FV-10 to GPC-FV-12 use a stub that returns the given result.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-FV-01 | Ada is current with `[FAVOR, SKIP]`; Bo holds `[ATTACK, TACOCAT]`; Cy holds no cards. | Click hand index `0`, then close the target chooser. | The target chooser receives only seat `1`; nothing is played, rendered or shown. | :white_check_mark: |
| GPC-FV-02 | Ada holds `[FAVOR]`; Bo, the only opponent, holds no cards. | Click hand index `0`. | Shows `play.card-not-playable` without opening the target chooser or playing a card. | :white_check_mark: |
| GPC-FV-03 | Same as GPC-FV-01. | Click `0`, choose seat `1`, then close the gift picker. | Plays Favor on Bo and renders the waiting snapshot; shows the handoff screen for `Bo`, then the gift picker with giver Bo and `[ATTACK, TACOCAT]`. The Favor stays pending. | :white_check_mark: |
| GPC-FV-04 | Same as GPC-FV-01. | Click `0`, then return seat `0` from the target chooser. | Plays nothing, because seat `0` was not offered. | :white_check_mark: |
| GPC-FV-05 | Same as GPC-FV-01. | Click `0`, choose seat `1`, then pick gift index `1`. | Bo gives Tacocat: shows `favor.gift-given`, renders Ada's turn in `ACTIONS_ALLOWED`, then shows the handoff screen for `Ada`. Ada holds `[SKIP, TACOCAT]`. | :white_check_mark: |
| GPC-FV-06 | Same as GPC-FV-01. | Click `0`, choose seat `1`, then pick gift index `2` (Bo's hand size). | Shows `play.invalid-hand-index` and renders the waiting snapshot; no handoff back to Ada; the Favor stays pending. | :white_check_mark: |
| GPC-FV-07 | Ada's Favor on Bo is pending after the gift picker was closed. | Click hand index `0`, then pick gift index `0`. | Does not play a card; shows the handoff screen for `Bo` and the gift picker again. Bo gives Attack and the turn returns to Ada. | :white_check_mark: |
| GPC-FV-08 | Ada's Favor on Bo is pending after the gift picker was closed. | Draw. | Shows `draw.pending-action`, renders the waiting snapshot, then shows the handoff screen for `Bo` and the gift picker again. | :white_check_mark: |
| GPC-FV-09 | Ada holds `[FAVOR, SKIP]`; the view has no Favor chooser. | Click hand index `0`. | The engine rejects the untargeted Favor; shows `play.card-not-playable` and renders. Nothing changes. | :white_check_mark: |
| GPC-FV-10 | `playCard` rejects with `ACTION_PENDING`. | Click hand index `0`. | Shows `play.action-pending` and renders the latest snapshot. | :white_check_mark: |
| GPC-FV-11 | `playCard` rejects with `NO_PENDING_ACTION`. | Click hand index `0`. | Shows `play.card-not-playable` and renders the latest snapshot. | :white_check_mark: |
| GPC-FV-12 | `playCard` rejects with `INVALID_RESPONDER`. | Click hand index `0`. | Shows `play.card-not-playable` and renders the latest snapshot. | :white_check_mark: |
| GPC-FV-13 | Same as GPC-FV-01; no Favor is pending. | Draw. | Draws normally: shows `draw.normal-card`, renders Bo's turn and shows the handoff screen for `Bo`; no gift picker opens. | :white_check_mark: |
| GPC-FV-14 | Same hands as GPC-FV-01; the view has the Favor chooser, but the turn actions accept no play commands. | Click hand index `0`. | Opens no target chooser; submits the single-card play and shows `play.card-not-playable`. | :white_check_mark: |
| GPC-FV-15 | Same hands as GPC-FV-01; the turn actions accept play commands but not Favor gifts. | Click hand index `0`. | Opens no target chooser; submits the single-card play and shows `play.card-not-playable`. | :white_check_mark: |
| GPC-FV-16 | Ada drew a Kitten without a Defuse, so the game is over; Bo holds `[FAVOR]`. | Click hand index `0`. | Opens no target chooser; shows `game.over` and renders the final snapshot. | :white_check_mark: |
| GPC-FV-17 | Same as GPC-FV-01. | Click hand index `-1`. | Opens no target chooser; shows `play.invalid-hand-index` and renders. Nothing changes. | :white_check_mark: |
| GPC-FV-18 | Same as GPC-FV-01. | Click hand index `2` (Ada's hand size). | Opens no target chooser; shows `play.invalid-hand-index` and renders. Nothing changes. | :white_check_mark: |
| GPC-FV-19 | Same as GPC-FV-01. | Click hand index `1` (`SKIP`). | Opens no target chooser; plays Skip, renders Bo's turn and shows the handoff screen for `Bo`. | :white_check_mark: |
| GPC-FV-20 | Same hands as GPC-FV-01; the engine rejects the targeted Favor with `INVALID_TARGET`. | Click `0` and choose seat `1`. | Shows `play.card-not-playable` and renders Ada's turn; no handoff screen or gift picker. | :white_check_mark: |
| GPC-FV-21 | Same as GPC-FV-01; the view has the Favor chooser but no handoff screen. | Click `0`, choose seat `1`, then pick gift index `1`. | Asks Bo for the gift directly, without a handoff screen. Bo gives Tacocat, `favor.gift-given` is shown, and Ada's turn is rendered. | :white_check_mark: |

## Method under test: `handlePlayCard(int handIndex)` for three of a kind

When the clicked card has at least two other cards with the same title and the
view implements `ThreeOfAKindViewPort`, the player picks the matching cards by
hand (the view offers the other cards with that title). The number of cards
decides the play: one non-cat card is a single play, two Cat Cards are a pair,
and any three cards with the same title are three of a kind. For three of a
kind the controller asks for a target among the other active players with cards
and for a card name, then submits `PlayCommand.triple`. The engine checks the
combo (`ThreeOfAKind.md`). These cases use the real engine from
`TurnEngineFactory` and a recording view.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-T3-01 | Ada holds `[TACOCAT, SKIP, TACOCAT, TACOCAT]`; Bo holds `[ATTACK, DEFUSE]`; the view supports three of a kind. | Click index `0`, pick indices `2` and `3`, choose seat `1` and name `DEFUSE` | Offers candidates `[2, 3]`, then the target chooser with seat `1`, then the card names for Bo; submits `triple(0, 2, 3, 1, DEFUSE)`; shows `triple.received` and renders Ada with `[SKIP, DEFUSE]`. | :white_check_mark: |
| GPC-T3-02 | Ada holds three Tacocats and `SKIP`; Bo holds `[ATTACK, DEFUSE]`. | Pick both other Tacocats, choose seat `1`, name `NOPE` | Submits the triple; shows `triple.missed`; Ada keeps only `[SKIP]` and Bo keeps both cards. | :white_check_mark: |
| GPC-T3-03 | Ada holds three Tacocats. | Click index `1` and cancel the card selection (Esc) | Offers candidates `[0, 2]`, then asks nothing else, submits nothing and does not render again. | :white_check_mark: |
| GPC-T3-04 | Ada holds three Tacocats; Bo holds `[DEFUSE]`. | Click index `0`, pick only index `2`, choose seat `1` | Two Cat Cards make a pair: submits `pair(0, 2, 1)` without asking for a name; Ada keeps the Tacocat at index `1` and takes Bo's Defuse. | :white_check_mark: |
| GPC-T3-05 | Ada holds `[SKIP x3]` (not Cat Cards); Bo holds `[DEFUSE]`. | Click index `2` and confirm without picking another card | Plays the clicked Skip as a single card: the turn passes to Bo and Ada keeps two Skips. | :white_check_mark: |
| GPC-T3-06 | Ada holds `[TACOCAT, SKIP, TACOCAT]`: only two Tacocats. | Click index `0` | Does not open the card selection; keeps the existing pair flow with candidate `[2]`. | :white_check_mark: |
| GPC-T3-07 | Ada holds three Tacocats; Bo has no cards. | Pick both other Tacocats | Shows the existing rejection feedback (`TARGET_HAND_EMPTY`) without opening the target or name chooser; nothing is played. | :white_check_mark: |
| GPC-T3-08 | Ada holds three Tacocats; Bo holds a card. | Pick both other Tacocats, then close the target chooser | Does not ask for a name and plays nothing. | :white_check_mark: |
| GPC-T3-09 | As GPC-T3-08. | Pick both, choose seat `1`, then close the name chooser | Plays nothing; both hands are unchanged. | :white_check_mark: |
| GPC-T3-10 | As GPC-T3-08. | Pick both, then return seat `0` (Ada herself, not offered) | Does not ask for a name and plays nothing. | :white_check_mark: |
| GPC-T3-11 | As GPC-T3-08. | Pick both and choose seat `1` | The name chooser offers every card type in `CardType` order except `EXPLODING_KITTEN`, which no player can hold. | :white_check_mark: |
| GPC-T3-12 | Ada holds three Tacocats; the view supports pairs but not three of a kind. | Click index `0` | Keeps the existing pair flow (candidates `[1, 2]`) without opening the card selection. | :white_check_mark: |
| GPC-T3-13 | The engine rejects the submitted triple with `INVALID_TARGET` (for example after a state change). | Pick both, choose seat `1` and `DEFUSE` | Shows the usual rejection feedback `play.card-not-playable`, not `triple.missed`, and renders the latest snapshot. | :white_check_mark: |
| GPC-T3-14 | Ada holds three Tacocats. | Click index `3` (one past the last card) | Does not open the card selection; the single-card play is rejected with `play.invalid-hand-index`. | :white_check_mark: |
| GPC-T3-15 | Ada holds three Tacocats. | Click index `-1` | Does not open the card selection; the single-card play is rejected with `play.invalid-hand-index`. | :white_check_mark: |
| GPC-T3-16 | Ada exploded, so Bo (holding three Tacocats) has won. | Click index `0` | Does not open the card selection; the play is rejected with `game.over`. | :white_check_mark: |
| GPC-T3-17 | Ada holds three Tacocats; the turn actions accept no play commands. | Click index `0` | Does not open the card selection; the single Tacocat is rejected with `play.card-not-playable`. | :white_check_mark: |
| GPC-T3-18 | Ada holds `[TACOCAT x3, SKIP]`. | Click index `0`; the view returns index `3` (the Skip, not a candidate) | Ignores the selection: asks nothing else and plays nothing. | :white_check_mark: |
| GPC-T3-19 | Ada holds three Tacocats; the view also supports pairs. | Click index `0` and confirm without picking another card | A single Cat Card cannot be played: shows `play.card-not-playable` and does not start the automatic pair flow. | :white_check_mark: |
| GPC-T3-20 | Ada holds `[SKIP x3]`. | Click index `0` and pick index `1` (two Skips) | Pairs need Cat Cards: shows `play.card-not-playable`, asks for no target and plays nothing. | :white_check_mark: |
| GPC-T3-21 | Ada holds four Tacocats. | Click index `0` and pick all three others | Four cards are not a combo: shows `play.card-not-playable` and plays nothing. | :white_check_mark: |
| GPC-T3-22 | Ada holds three Tacocats. | Click index `0`; the view returns index `1` twice | Ignores the selection: asks nothing else and plays nothing. | :white_check_mark: |

## Nope responses

Uses the real `TurnEngine` from `TurnEngineFactory` (rules in `NopeWindow.md`). While the engine
returns `AWAITING_NOPE`, the controller asks every Nope holder of the round (`getNopeRound()`) in
one question through `NopeViewPort.requestNope(holders, cardPlayer, card)`. It passes for the holders
ahead of the chosen one and plays that player's Nope, then asks the next round; "nobody" passes for
everyone left. Closing the question counts as nobody, so a play never stays half finished. The card
shown is the newest discard: the played card first, then the latest Nope.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-NP-01 | Ada holds `[SKIP]`; Bo holds `[NOPE]` and answers `PASS`. | `handlePlayCard(0)` | Bo is asked once about Ada's Skip; the Skip runs and Bo is rendered as the current player. | :white_check_mark: |
| GPC-NP-02 | Ada holds `[SKIP]`; Bo holds `[NOPE]` and answers `PLAY_NOPE`. | `handlePlayCard(0)` | Shows `nope.cancelled`; Ada is rendered as the current player again. | :white_check_mark: |
| GPC-NP-03 | Ada holds `[SKIP, NOPE]`; Bo holds `[NOPE]`; both answer `PLAY_NOPE`. | `handlePlayCard(0)` | Bo is asked about Ada's Skip, then Ada is asked about Bo's Nope; the Skip runs and Bo becomes current. | :white_check_mark: |
| GPC-NP-04 | The view has no Nope support; Ada holds `[SKIP]`; Bo holds `[NOPE]`. | `handlePlayCard(0)` | Every answer counts as a pass: the Skip runs and Bo becomes current. | :white_check_mark: |
| GPC-NP-05 | Three players; Ada holds `[FAVOR]` and picks Bo; Cy holds `[NOPE]` and answers `PLAY_NOPE`. | `handlePlayCard(0)` | Shows `nope.cancelled`; Bo is never asked for a gift. | :white_check_mark: |
| GPC-NP-06 | Ada holds `[FAVOR]` and picks Bo; Bo holds `[ATTACK, NOPE]` and answers `PASS`. | `handlePlayCard(0)` | Bo is asked for a gift after the Nope question. | :white_check_mark: |
| GPC-NP-07 | Ada holds three Tacocats, picks one more and pairs them on Bo; Bo holds `[ATTACK, NOPE]` and answers `PLAY_NOPE`. | `handlePlayCard(0)` | Shows `nope.cancelled`; Ada keeps one Tacocat and Bo keeps his Attack. | :white_check_mark: |
| GPC-NP-08 | Ada plays three Tacocats on Bo naming `DEFUSE`; Bo holds `[DEFUSE, NOPE]` and answers `PLAY_NOPE`. | `handlePlayCard(0)` | Shows `nope.cancelled` and not `triple.missed`; Bo keeps his Defuse. | :white_check_mark: |
| GPC-NP-09 | Ada holds `[SNIFF_TEST]`; Bo holds `[NOPE]` and answers `PLAY_NOPE`. | `handlePlayCard(0)` | Shows `nope.cancelled` and no Sniff Test message. | :white_check_mark: |
| GPC-NP-10 | Ada holds `[CAT_TAX]`; Bo holds `[NOPE, ATTACK]` and answers `PLAY_NOPE`. | `handlePlayCard(0)` | Shows `nope.cancelled` and not `cattax.collected`; Ada takes nothing. | :white_check_mark: |
| GPC-NP-11 | Ada holds `[SNIFF_TEST]`; the draw pile has no Kitten; Bo holds `[NOPE]` and answers `PASS`. | `handlePlayCard(0)` | After the Nope question the sniffed top card is shown to Ada with `sniff.safe`. | :white_check_mark: |
| GPC-NP-12 | Ada holds `[NOPE, SKIP]` during her own turn; no window is open. | `handlePlayCard(0)` | Shows `nope.not-now` instead of the generic message; Ada keeps both cards and her turn. | :white_check_mark: |
| GPC-NP-13 | Three players; Ada holds `[SKIP]`; Bo and Cy hold `[NOPE]`; the view picks Cy, then nobody. | `handlePlayCard(0)` | One question lists Bo and Cy; Bo passes and Cy's Nope cancels the Skip; the next question offers only Bo. Shows `nope.cancelled`; Bo keeps his Nope. | :white_check_mark: |
| GPC-NP-14 | As GPC-NP-13; the view answers nobody. | `handlePlayCard(0)` | One question only; the Skip runs and Bo becomes current; Bo and Cy keep their Nopes. | :white_check_mark: |
| GPC-NP-15 | Ada holds `[SKIP, NOPE]`; Bo holds `[NOPE]`; the view answers Ada's seat, which was not offered. | `handlePlayCard(0)` | Counts as nobody: the Skip runs and Ada keeps her Nope. | :white_check_mark: |
| GPC-NP-16 | Ada drew a Kitten and closed the Defuse placement, so the Defuse is pending; she holds `[DEFUSE, NOPE]`. | `handlePlayCard(1)` (the Nope) | Shows the usual `play.defuse-required`, not `nope.not-now`. | :white_check_mark: |
| GPC-NP-17 | Three players; Ada holds `[CAT_TAX, SKIP]`; Bo holds `[NOPE, ATTACK]`; Cy holds `[NOPE]`; the view picks Bo, then Cy. | `handlePlayCard(0)` | After two Nopes Bo has no more cards than Ada, so nobody pays: shows `cattax.no-payer`, not `cattax.collected`. | :white_check_mark: |
| GPC-NP-18 | Ada holds `[FAVOR, NOPE]` and picks Bo, whose only card is a Nope; the view picks Bo, then Ada. | `handlePlayCard(0)` | The Favor runs after two Nopes, but Bo has no cards left: shows `favor.no-cards` and asks for no gift. | :white_check_mark: |
| GPC-NP-19 | Ada holds `[CAT_TAX, NOPE, SKIP]`; Bo holds `[NOPE, ATTACK, SHUFFLE, FAVOR]`; the view picks Bo, then Ada. | `handlePlayCard(0)` | Ada spends her own Nope, and Bo still has more cards, so Cat Tax collects one: shows `cattax.collected`. | :white_check_mark: |

## Message keys

The controller looks up the message for a draw status, a play failure and a
Defuse result in three maps. These cases check that no value is left without
a message, so a new enum value fails a test instead of showing nothing.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GPC-MSG-01 | The draw message map is built. | Every `DrawStatus` value | Each value has a message key. | :white_check_mark: |
| GPC-MSG-02 | The play failure message map is built. | Every `PlayFailure` value except `NONE` | Each value has a message key. | :white_check_mark: |
| GPC-MSG-03 | The play failure message map is built. | `PlayFailure.NONE` | No message key: nothing failed, so nothing is shown. | :white_check_mark: |
| GPC-MSG-04 | The Defuse message map is built. | Every `DefuseResult` value | Each value has a message key. | :white_check_mark: |
