# BVA: TimeReversalEffect

Original card proposal:
`docs/design/original-card-time-reversal.md`.

Decks are written from top to bottom. The effect reverses up to the top three
cards, reveals the resulting order and keeps the current turn.

## Method under test: `canPlay(Player, Deck)`

| ID    | State of the system                                          | Input                 | Expected output                                                                          | Implemented? |
|-------|--------------------------------------------------------------|-----------------------|------------------------------------------------------------------------------------------|--------------|
| TR-01 | Deck is `[ATTACK, SKIP, FAVOR]`; player holds Time Reversal. | Valid player and deck | Returns `true`; deck and hand remain unchanged.                                          | Yes          |
| TR-02 | Deck is empty; player holds Time Reversal.                   | Valid player and deck | Returns `true`; deck and hand remain unchanged.                                          | Yes          |
| TR-03 | Deck is `[ATTACK, SKIP, FAVOR]`.                             | `player = null`       | Throws `NullPointerException` with `"Player must not be null."`; deck remains unchanged. | Yes          |
| TR-04 | Player holds Time Reversal.                                  | `deck = null`         | Throws `NullPointerException` with `"Deck must not be null."`; hand remains unchanged.   | Yes          |

## Method under test: `play(Player, Deck)`

| ID    | State of the system                      | Input                 | Expected output                                                                                       | Implemented? |
|-------|------------------------------------------|-----------------------|-------------------------------------------------------------------------------------------------------|--------------|
| TR-05 | Deck is `[ATTACK, SKIP, FAVOR, DEFUSE]`. | Valid player and deck | Deck becomes `[FAVOR, SKIP, ATTACK, DEFUSE]`; reveals `[FAVOR, SKIP, ATTACK]`; does not end the turn. | Yes          |
| TR-06 | Deck is `[ATTACK, SKIP]`.                | Valid player and deck | Deck becomes `[SKIP, ATTACK]`; reveals both cards; does not end the turn.                             | No           |
| TR-07 | Deck is `[ATTACK]`.                      | Valid player and deck | Preserves the same card; reveals `[ATTACK]`; does not end the turn.                                   | No           |
| TR-08 | Deck is empty.                           | Valid player and deck | Deck remains empty; reveals nothing; does not end the turn.                                           | No           |
| TR-09 | Deck is `[ATTACK, SKIP, FAVOR]`.         | `player = null`       | Throws `NullPointerException` with `"Player must not be null."`; deck remains unchanged.              | No           |
| TR-10 | Player holds Time Reversal.              | `deck = null`         | Throws `NullPointerException` with `"Deck must not be null."`; hand remains unchanged.                | No           |