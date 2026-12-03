# BVA: ShuffleEffect

The Shuffle effect randomizes the Deck without adding, removing or replacing
card objects. It does not change the player's hand, reveal cards or end the turn.

## Method under test: `canPlay(Player, Deck)`

| ID    | State of the system                             | Input                 | Expected output                                                                     | Implemented? |
|-------|-------------------------------------------------|-----------------------|-------------------------------------------------------------------------------------|--------------|
| SH-01 | Deck is `[ATTACK, SKIP]`; player holds Shuffle. | Valid player and deck | Returns `true`; deck and hand are unchanged.                                        | Yes          |
| SH-02 | Deck is empty; player holds Shuffle.            | Valid player and deck | Returns `true`; deck and hand are unchanged.                                        | No           |
| SH-03 | Deck is `[ATTACK, SKIP]`.                       | `player = null`       | Throws `NullPointerException` with `"Player must not be null."`; deck is unchanged. | No           |
| SH-04 | A player holds Shuffle.                         | `deck = null`         | Throws `NullPointerException` with `"Deck must not be null."`; hand is unchanged.   | No           |

## Method under test: `play(Player, Deck)`

| ID    | State of the system                                             | Input                 | Expected output                                                                                                                  | Implemented? |
|-------|-----------------------------------------------------------------|-----------------------|----------------------------------------------------------------------------------------------------------------------------------|--------------|
| SH-05 | Deck is empty; player holds Shuffle.                            | Valid player and deck | Completes normally; reveals nothing, does not end the turn, and changes nothing.                                                 | No           |
| SH-06 | Deck contains one `ATTACK`; player holds Shuffle.               | Valid player and deck | Preserves the same card object; reveals nothing, does not end the turn, and leaves the hand unchanged.                           | No           |
| SH-07 | Deck is `[ATTACK, SKIP]`; injected `Random` always returns `0`. | Valid player and deck | Deck becomes `[SKIP, ATTACK]` with the same card objects; reveals nothing, does not end the turn, and leaves the hand unchanged. | No           |
| SH-08 | Deck is `[ATTACK, SKIP]`.                                       | `player = null`       | Throws `NullPointerException` with `"Player must not be null."`; deck is unchanged.                                              | No           |
| SH-09 | A player holds Shuffle.                                         | `deck = null`         | Throws `NullPointerException` with `"Deck must not be null."`; hand is unchanged.                                                | No           |