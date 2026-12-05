# BVA: Three of a Kind

Original Edition special combo (rulebook, "Three of a kind"): "When you play 3
matching cards (any 3 cards with the same title), you get to pick a player and
name a card. If they have that card, they must give one to you. If they don't
have it, you get nothing. Ignore the instructions on the cards when you play a
combo."

`TurnEngine.playCard(PlayCommand.triple(first, second, third, target, requestedCard))`
handles it. The three cards go to the discard pile in hand order and the turn
continues. A received card is reported as the only revealed card, so only the
current player sees it. Pairs still require Cat Cards (`CatPairPlay.md`).

## Method under test: `TurnEngine.playCard(PlayCommand)` with a triple command

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| T3-01 | Ada holds `[TACOCAT, TACOCAT, TACOCAT, SKIP]`; Bo (seat 1) holds `[ATTACK, DEFUSE]`. | `triple(0, 1, 2, 1, DEFUSE)` | Returns `CONTINUE_TURN / NONE` revealing `[DEFUSE]`; Ada holds `[SKIP, DEFUSE]`, Bo holds `[ATTACK]`; the three Tacocats are discarded; Ada stays current with one turn left; the deck is unchanged. | :white_check_mark: |
| T3-02 | Ada holds three Tacocats and `SKIP`; Bo holds `[ATTACK, DEFUSE]`. | `triple(0, 1, 2, 1, NOPE)` | Returns `CONTINUE_TURN` with no revealed card; the three Tacocats are discarded and no card moves between Ada and Bo. | :white_check_mark: |
| T3-03 | Ada holds `[TACOCAT, TACOCAT, SKIP]`; Bo holds `[ATTACK, DEFUSE]`. | `triple(0, 1, 2, 1, DEFUSE)` | Returns `REJECTED / INVALID_SELECTION`; hands, discard pile, current player and phase are unchanged. | :white_check_mark: |
| T3-04 | Ada holds `[SKIP, SKIP, SKIP]` (not Cat Cards); Bo holds `[DEFUSE]`. | `triple(0, 1, 2, 1, DEFUSE)` | Any three cards with the same title form the combo and Skip's own effect is ignored: Ada takes the Defuse and stays current with one turn left. | :white_check_mark: |
| T3-05 | Ada holds three Tacocats. | `triple(0, 0, 1, 1, DEFUSE)` | Returns `REJECTED / INVALID_SELECTION`: one card cannot be used twice; nothing changes. | :white_check_mark: |
| T3-06 | Ada holds three cards. | `triple(0, 1, 3, 1, DEFUSE)` (third index equals the hand size) | Returns `REJECTED / INVALID_HAND_INDEX`; nothing changes. | :white_check_mark: |
| T3-07 | Ada (seat 0) holds three Tacocats. | `triple(0, 1, 2, 0, DEFUSE)` (Ada names herself) | Returns `REJECTED / INVALID_TARGET`; nothing changes. | :white_check_mark: |
| T3-08 | Ada holds three Tacocats; Bo (seat 1) is eliminated; a third player holds a Defuse. | `triple(0, 1, 2, 1, DEFUSE)` | Returns `REJECTED / INVALID_TARGET`; nothing changes. | :white_check_mark: |
| T3-09 | Two players; Ada holds three Tacocats. | `triple(0, 1, 2, 2, DEFUSE)` (seat equals the player count) | Returns `REJECTED / INVALID_TARGET`; nothing changes. | :white_check_mark: |
| T3-10 | Ada holds three Tacocats; Bo has no cards. | `triple(0, 1, 2, 1, DEFUSE)` | Returns `REJECTED / TARGET_HAND_EMPTY`, as for a pair: a player with no cards cannot be chosen. Nothing changes. | :white_check_mark: |
| T3-11 | Bo holds `[DEFUSE, ATTACK, DEFUSE]`. | `triple(0, 1, 2, 1, DEFUSE)` | Exactly one Defuse moves (Bo's first one); Bo keeps `[ATTACK, DEFUSE]`. | :white_check_mark: |
| T3-12 | Ada holds `[BEARD_CAT, SKIP, BEARD_CAT, BEARD_CAT, FAVOR]`. | `triple(3, 0, 2, 1, ATTACK)` | Removes exactly the three Beard Cats in any index order; Ada keeps `[SKIP, FAVOR]` and gets Bo's Attack; the top discard is a Beard Cat. | :white_check_mark: |
| T3-13 | Ada drew a Kitten and must choose where to put it back. | A valid `triple(...)` | Returns `REJECTED / DEFUSE_RESOLUTION_REQUIRED`; Ada keeps her cards and the Defuse stays pending. | :white_check_mark: |
| T3-14 | Ada exploded, so Bo has won. | Bo submits a valid-looking `triple(0, 1, 2, 0, SKIP)` | Returns `REJECTED / GAME_OVER`; Bo keeps his cards. | :white_check_mark: |
