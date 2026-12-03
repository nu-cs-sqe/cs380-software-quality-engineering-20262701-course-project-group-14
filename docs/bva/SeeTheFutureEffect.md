# BVA: SeeTheFutureEffect
Decks are written from top to bottom. The effect reveals up to the top three
card types without changing the Deck or the player's hand. Playing See the
Future does not end the turn.

## Method under test: `canPlay(Player, Deck)`

| ID     | State of the system                            | Input                 | Expected output                                                                     | Implemented? |
|--------|------------------------------------------------|-----------------------|-------------------------------------------------------------------------------------|--------------|
| STF-01 | Deck is `[SKIP]`; player holds See the Future. | Valid player and deck | Returns `true`; deck and hand are unchanged.                                        | Yes          |
| STF-02 | Deck is empty; player holds See the Future.    | Valid player and deck | Returns `true`; deck and hand are unchanged.                                        | Yes          |
| STF-03 | Deck is `[SKIP]`.                              | `player = null`       | Throws `NullPointerException` with `"Player must not be null."`; deck is unchanged. | No           |
| STF-04 | A player holds See the Future.                 | `deck = null`         | Throws `NullPointerException` with `"Deck must not be null."`; hand is unchanged.   | No           |

## Method under test: `play(Player, Deck)`

| ID     | State of the system                                                   | Input                 | Expected output                                                                            | Implemented? |
|--------|-----------------------------------------------------------------------|-----------------------|--------------------------------------------------------------------------------------------|--------------|
| STF-05 | Deck is `[SKIP, ATTACK, DEFUSE, FAVOR]`; player holds See the Future. | Valid player and deck | Reveals `[SKIP, ATTACK, DEFUSE]`; does not end the turn; deck and hand are unchanged.      | No           |
| STF-06 | Deck is `[SKIP, ATTACK, DEFUSE]`; player holds See the Future.        | Valid player and deck | Reveals all three card types in order; does not end the turn; deck and hand are unchanged. | No           |
| STF-07 | Deck is `[SKIP, ATTACK]`; player holds See the Future.                | Valid player and deck | Reveals both card types in order; does not end the turn; deck and hand are unchanged.      | No           |
| STF-08 | Deck is `[SKIP]`; player holds See the Future.                        | Valid player and deck | Reveals `[SKIP]`; does not end the turn; deck and hand are unchanged.                      | No           |
| STF-09 | Deck is empty; player holds See the Future.                           | Valid player and deck | Reveals an empty list; does not end the turn; deck and hand are unchanged.                 | No           |
| STF-10 | Deck is `[SKIP, ATTACK, DEFUSE]`.                                     | `player = null`       | Throws `NullPointerException` with `"Player must not be null."`; deck is unchanged.        | No           |
| STF-11 | A player holds See the Future.                                        | `deck = null`         | Throws `NullPointerException` with `"Deck must not be null."`; hand is unchanged.          | No           |