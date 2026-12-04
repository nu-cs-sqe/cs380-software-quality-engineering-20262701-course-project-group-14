# FavorFlow BVA

`FavorFlow` is the pending action that `TurnEngine` holds after the current
player plays Favor on another player (see `docs/design/card-action-contracts.md`).
It waits until the target gives the requester one card of the target's choice.

Players A and B sit at seats 0 and 1. Unless stated otherwise, A is the
requester, B is the target, and no player is eliminated. `TurnEngine` removes
Favor from A's hand before it creates the flow, so the hands listed here do not
include it. Connecting the flow to `TurnEngine` follows once the pending-action
slot from #56 is on `main`.

## Constructor under test: `FavorFlow(Player requester, Player target, int targetIndex)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| FF-01 | A holds `[SKIP]`; B holds `[ATTACK, TACOCAT]`. | `requester = A`, `target = B`, `targetIndex = 1` | Phase is `AWAITING_FAVOR_GIFT`; target index is `1`; both hands are unchanged. | :white_check_mark: |
| FF-02 | A holds `[SKIP]`; B holds `[ATTACK]`. | `targetIndex = 0` (smallest seat) | Target index is `0`. | :white_check_mark: |
| FF-03 | A holds `[SKIP]`; B holds `[ATTACK]`. | `targetIndex = -1` | Throws `IllegalArgumentException` with `"Target index must not be negative."` | :white_check_mark: |
| FF-04 | B holds `[ATTACK]`. | `requester = null` | Throws `NullPointerException` with `"Requester must not be null."` | :white_check_mark: |
| FF-05 | A holds `[SKIP]`. | `target = null` | Throws `NullPointerException` with `"Target must not be null."` | :white_check_mark: |
| FF-06 | A holds `[SKIP]`. | `requester = A`, `target = A`, `targetIndex = 0` | Throws `IllegalArgumentException` with `"Target must be another player."` | :white_check_mark: |
| FF-07 | A holds `[SKIP]`; B is eliminated and holds `[ATTACK]`. | `target = B` | Throws `IllegalArgumentException` with `"Target must still be in the game."` | :white_check_mark: |
| FF-08 | A holds `[SKIP]`; B holds no cards. | `target = B` | Throws `IllegalArgumentException` with `"Target must have a card to give."` | :white_check_mark: |
| FF-09 | A holds `[SKIP]`; B holds only `[ATTACK]` (one card). | `target = B` | Phase is `AWAITING_FAVOR_GIFT`; B's hand is unchanged. | :white_check_mark: |

## Method under test: `getChoices(int respondingIndex)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| FF-10 | Flow from A to B; B holds `[ATTACK, TACOCAT]`. | `respondingIndex = 1` (B) | Returns `[ATTACK, TACOCAT]` in hand order; both hands are unchanged. | :white_check_mark: |
| FF-11 | Flow from A to B; B holds `[ATTACK, TACOCAT]`. | `respondingIndex = 0` (A) | Returns an empty list. | :white_check_mark: |

## Method under test: `submitGift(int respondingIndex, int handIndex)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| FF-12 | Flow from A to B; A holds `[SKIP]`; B holds `[ATTACK, TACOCAT]`. | `respondingIndex = 1`, `handIndex = 0` | Returns `CONTINUE_TURN` with no failure and no revealed cards; A holds `[SKIP, ATTACK]` (the same card objects); B holds `[TACOCAT]`. | :white_check_mark: |
| FF-13 | Same as FF-12. | `respondingIndex = 1`, `handIndex = 1` (last card) | Returns `CONTINUE_TURN`; A holds `[SKIP, TACOCAT]`; B holds `[ATTACK]`. | :white_check_mark: |
| FF-14 | Flow from A to B; B holds only `[ATTACK]`. | `respondingIndex = 1`, `handIndex = 0` | Returns `CONTINUE_TURN`; A holds `[SKIP, ATTACK]`; B holds no cards. | :white_check_mark: |
| FF-15 | Same as FF-12. | `respondingIndex = 0` (A), `handIndex = 0` | Returns `REJECTED` with `INVALID_RESPONDER`; both hands are unchanged. | :white_check_mark: |
| FF-16 | Same as FF-12. | `respondingIndex = 1`, `handIndex = -1` | Returns `REJECTED` with `INVALID_HAND_INDEX`; both hands are unchanged. | :white_check_mark: |
| FF-17 | Same as FF-12. | `respondingIndex = 1`, `handIndex = 2` (B's hand size) | Returns `REJECTED` with `INVALID_HAND_INDEX`; both hands are unchanged. | :white_check_mark: |
| FF-18 | Same as FF-12, and B already gave `ATTACK` with `handIndex = 0`. | `respondingIndex = 1`, `handIndex = 0` again | Returns `REJECTED` with `NO_PENDING_ACTION`; A keeps `[SKIP, ATTACK]`; B keeps `[TACOCAT]`. | :white_check_mark: |
