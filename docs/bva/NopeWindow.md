# BVA: Nope Window

Original Edition rule (rulebook, "Nope"): "Stop any action except for an
Exploding Kitten or a Defuse Card. Imagine that any card beneath a Nope Card
never existed. A Nope can also be played on another Nope to negate it and
create a Yup, and so on. [...] Any cards that have been Noped are lost. Leave
them in the Discard Pile. You can even play a Nope on a SPECIAL COMBO."

`TurnEngine` implements `NopeActions` with a `NopeWindow` in the single
pending-action slot (`docs/design/card-action-contracts.md`). Same-device
rules for this hot-seat game:

- A played action card or combo goes to the discard pile first. If another
  player who is still in the game holds a Nope, the engine opens a window and
  returns `AWAITING_NOPE` instead of running the effect. If nobody else holds
  a Nope, the effect runs at once, as before.
- Only players who hold a Nope are asked, one at a time, in stable seat order
  starting after the player who played the latest card. That player cannot
  counter their own card. After a Nope, a new round starts after the player
  who played it, and the previous card player may answer.
- An odd number of Nopes cancels the action (`CANCELLED_BY_NOPE`); the turn
  continues and every played card stays in the discard pile. An even number
  runs the original effect, and `respondToNope` returns the effect's result.
- Effects that depend on another player's hand look at it when they run, after
  the window closes.
- Exploding Kittens and Defuse never open a window. Clicking a Nope outside a
  window is still `CARD_NOT_PLAYABLE`.

## Method under test: `TurnEngine.playCard(...)` opening a window

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| NW-01 | Ada (seat 0) holds `[SKIP]`; Bo holds `[ATTACK]`. | `playCard(0)` | Returns `TURN_ENDED` at once; Bo is current; the phase is `ACTIONS_ALLOWED`; no window opens. | :white_check_mark: |
| NW-02 | Ada holds `[SKIP]`; Bo holds `[NOPE]`. | `playCard(0)` | Returns `AWAITING_NOPE / NONE`; the phase is `AWAITING_NOPE`; the Skip is the top discard; Ada is still current with one turn; Bo keeps his Nope; the snapshot reports Nope responder `1`. | :white_check_mark: |
| NW-03 | Ada holds `[SKIP, NOPE]`; Bo holds `[ATTACK]`. | `playCard(0)` | Returns `TURN_ENDED`: Ada cannot counter her own card, so no window opens. | :white_check_mark: |
| NW-04 | Three players; Ada holds `[SKIP]`; Bo is eliminated but still holds `[NOPE]`; Cy holds `[ATTACK]`. | `playCard(0)` | Returns `TURN_ENDED`: eliminated players are never asked. | :white_check_mark: |

## Method under test: `TurnEngine.respondToNope(int, boolean)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| NW-05 | Ada played Skip; Bo (holding `[NOPE]`) is asked. | `respondToNope(1, false)` | Returns `TURN_ENDED`: the Skip runs, Bo becomes current, the phase is `ACTIONS_ALLOWED`, and Bo keeps his Nope. | :white_check_mark: |
| NW-06 | Ada played Skip; Bo (holding `[NOPE]`) is asked; Ada holds no Nope. | `respondToNope(1, true)` | Returns `CANCELLED_BY_NOPE / NONE`; Ada stays current with one turn; the discard pile is `[SKIP, NOPE]`; Bo has no cards; the phase is `ACTIONS_ALLOWED`. | :white_check_mark: |
| NW-07 | Ada played Skip and still holds `[NOPE]`; Bo (holding `[NOPE]`) is asked. | `respondToNope(1, true)` | Returns `AWAITING_NOPE`; the responder is now Ada (`0`), who may answer Bo's Nope. | :white_check_mark: |
| NW-08 | As NW-07, after Bo played his Nope. | `respondToNope(0, true)` | Two Nopes restore the Skip: returns `TURN_ENDED`, Bo is current, and the discard pile holds the Skip and both Nopes. | :white_check_mark: |
| NW-09 | Four players; Ada played Skip; Bo holds no Nope; Cy and Dee hold `[NOPE]`. | Read the snapshot, then `respondToNope(2, false)` | Cy (`2`) is asked first; after her pass, returns `AWAITING_NOPE` with Dee (`3`) as the responder. | :white_check_mark: |
| NW-10 | Three players; Cy (seat 2) is current and plays Skip; Ada and Bo hold `[NOPE]`. | Read the snapshot. | The order wraps around the table: Ada (`0`) is asked first. | :white_check_mark: |
| NW-11 | Three players; Ada played Skip and holds `[NOPE]`; Bo and Cy hold `[NOPE]`. | `respondToNope(1, true)` | The new round starts after Bo: Cy (`2`) is asked before Ada. | :white_check_mark: |
| NW-12 | Ada played Skip; Bo is asked; Cy also holds a Nope. | `respondToNope(2, true)` | Returns `REJECTED / INVALID_RESPONDER`; Bo is still the responder and every hand is unchanged. | :white_check_mark: |
| NW-13 | No window is open. | `respondToNope(1, true)` | Returns `REJECTED / NO_PENDING_ACTION`; nothing changes. | :white_check_mark: |

## Methods under test: other writes while a window is open

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| NW-14 | A window is open for Ada's Skip. | `draw()` | Returns `REJECTED_PENDING_ACTION`; the deck and hands are unchanged. | :white_check_mark: |
| NW-15 | A window is open for Ada's Skip; Ada still holds a Shuffle. | `playCard(0)` | Returns `REJECTED / ACTION_PENDING`; Ada keeps the Shuffle. | :white_check_mark: |

## Methods under test: `TurnEngine.canPlayNope(int)` and the snapshot's Nope round

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| NW-16 | A window is open and Bo (seat 1) is the responder. | `canPlayNope(1)` | Returns `true`. | :white_check_mark: |
| NW-17 | A window is open; Bo is the responder; Cy (seat 2) also holds a Nope. | `canPlayNope(2)` | Returns `false`: it is not Cy's turn to answer. | :white_check_mark: |
| NW-18 | No window is open; Bo holds a Nope. | `canPlayNope(1)` | Returns `false`. | :white_check_mark: |
| NW-28 | Four players; Ada played Skip; Bo holds no Nope; Cy and Dee hold `[NOPE]`. | Read the snapshot, then `respondToNope(2, false)` and read it again. | The snapshot lists the round `[2, 3]`, then `[3]` after Cy passes. | :white_check_mark: |

## Targeted actions and combos

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| NW-19 | Three players; Ada plays Favor on Bo; Cy holds `[NOPE]`. | `respondToNope(2, true)` | Returns `CANCELLED_BY_NOPE`; no gift is requested; Bo's hand is unchanged; the phase is `ACTIONS_ALLOWED`. | :white_check_mark: |
| NW-20 | Ada plays Favor on Bo, who holds `[ATTACK, NOPE]`. | `respondToNope(1, false)` | Returns `AWAITING_FAVOR_GIFT`; the pending Favor target is Bo (`1`). | :white_check_mark: |
| NW-21 | Ada plays Favor on Bo, whose only card is a Nope; Ada also holds a Nope. | Bo plays his Nope, then Ada plays hers. | The Favor runs with Bo's hand empty: returns `CONTINUE_TURN` with no card moved and the phase `ACTIONS_ALLOWED`. | :white_check_mark: |
| NW-22 | Ada plays a Tacocat pair on Bo, who holds `[ATTACK, NOPE]`. | `respondToNope(1, true)` | Returns `CANCELLED_BY_NOPE`; both Tacocats are discarded; Bo keeps `[ATTACK]` and Ada takes nothing. | :white_check_mark: |
| NW-23 | As NW-22. | `respondToNope(1, false)` | The pair runs: Ada takes Bo's card at the random index and the turn continues. | :white_check_mark: |
| NW-24 | Ada plays a Tacocat pair on Bo, whose only card is a Nope; Ada also holds a Nope. | Bo plays his Nope, then Ada plays hers. | The pair runs with Bo's hand empty: returns `CONTINUE_TURN` and nothing is stolen. | :white_check_mark: |
| NW-25 | Ada plays three Tacocats on Bo naming `DEFUSE`; Bo holds `[DEFUSE, NOPE]`. | `respondToNope(1, true)` | Returns `CANCELLED_BY_NOPE`; the three Tacocats are discarded; Bo keeps his Defuse. | :white_check_mark: |
| NW-26 | As NW-25. | `respondToNope(1, false)` | Returns `CONTINUE_TURN` revealing `[DEFUSE]`; Ada takes Bo's Defuse. | :white_check_mark: |
| NW-27 | Ada plays See the Future; Bo holds `[NOPE]`; the deck is `[SKIP, SHUFFLE, ATTACK, FAVOR]`. | `respondToNope(1, false)` | Returns `CONTINUE_TURN` revealing `[SKIP, SHUFFLE, ATTACK]`. | :white_check_mark: |
| NW-29 | Three players; Ada plays Cat Tax and keeps one card; Bo holds `[NOPE, ATTACK]` (the most cards); Cy holds `[NOPE]`. | Bo plays his Nope, then Cy plays hers; nobody holds another Nope. | Cat Tax runs after two Nopes but compares hand sizes again: Bo now has one card, no more than Ada, so no card moves. Returns `CONTINUE_TURN`. | :white_check_mark: |

## Time Reversal interaction

| ID       | State of the system                                                                           | Input                                                   | Expected output                                                                                                                                                              | Implemented? |
|----------|-----------------------------------------------------------------------------------------------|---------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------|
| NW-TR-01 | Ada holds Time Reversal; Bo holds Nope. The deck is `[ATTACK, SKIP, FAVOR, DEFUSE]`.          | Ada plays Time Reversal; Bo plays Nope.                 | The action is cancelled, no cards are revealed, the deck remains unchanged, both played cards are discarded, and Ada remains current.                                        | Yes          |
| NW-TR-02 | Ada holds Time Reversal and Nope; Bo holds Nope. The deck is `[ATTACK, SKIP, FAVOR, DEFUSE]`. | Ada plays Time Reversal; Bo plays Nope; Ada plays Nope. | Time Reversal runs once, revealing `[FAVOR, SKIP, ATTACK]`; the deck becomes `[FAVOR, SKIP, ATTACK, DEFUSE]`, all three played cards are discarded, and Ada remains current. | Yes          |