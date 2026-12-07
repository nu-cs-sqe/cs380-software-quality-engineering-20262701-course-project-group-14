# TurnEngineFactory BVA

## Method under test: `create(GameState state)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| TEF-01 | No engine exists. | `state = null` | Throws `NullPointerException` with `"Game state must not be null."`; no engine is created. | :white_check_mark: |
| TEF-02 (W9-IT04) | Two active players exist. Player 1 holds Attack. The deck contains Skip followed by Favor. | Create the turn actions, play Attack, and draw twice. | Attack goes to the discard pile and Player 2 starts with two turns. After the first draw, Player 2 has one turn left. After the second draw, Player 2 holds both drawn cards and Player 1 becomes current. | :white_check_mark: |
| TEF-03 | Two active players exist; Player 1 holds Skip. | The valid game state | Returns turn actions in which playing Skip succeeds, discards Skip, and passes control to Player 2. | :white_check_mark: |
| TEF-07 | Two active players exist. Player 1 holds Sniff Test. The deck is `[EXPLODING_KITTEN, SKIP]`. | Create the turn actions, play Sniff Test, then draw. | Playing returns `CONTINUE_TURN` and reveals `[EXPLODING_KITTEN]`; Sniff Test is discarded and Player 1 stays current. The draw is a normal `SKIP`, control passes to Player 2, and the Kitten is the only card left in the deck. | :white_check_mark: |
| TEF-08 | Two active players exist. Player 1 holds Sniff Test. The deck is empty. | Create the turn actions and play Sniff Test. | Returns `REJECTED / PRECONDITION_NOT_MET`; Sniff Test stays in Player 1's hand, nothing is discarded, and Player 1 stays current. | :white_check_mark: |
| TEF-09 | Two active players exist. Player 1 holds See the Future. The deck contains Skip, Favor, Shuffle, and Attack from top to bottom. | Create the turn actions and play See the Future. | Returns `CONTINUE_TURN` and reveals Skip, Favor, and Shuffle in top-to-bottom order. See the Future is discarded, Player 1 remains current, and the deck order and size are unchanged. | :white_check_mark: |
| TEF-10 | Two active players exist. Player 1 holds See the Future and the deck is empty. | Create the turn actions and play See the Future. | Returns `CONTINUE_TURN` with no revealed cards. See the Future is discarded, Player 1 remains current, and the deck remains empty. | :white_check_mark: |
| TEF-11 | Two active players exist. Player 1 holds Shuffle. The deck contains Attack, Skip, Favor, and See the Future from top to bottom and uses a fixed random source returning zero. | Create the turn actions and play Shuffle. | Returns `CONTINUE_TURN` with no revealed cards. Shuffle is discarded, Player 1 remains current, and the deck contains the same cards in the deterministic shuffled order `[SKIP, FAVOR, SEE_THE_FUTURE, ATTACK]`. | :white_check_mark: |
| TEF-12 | Two active players exist. Player 1 holds Shuffle and the deck is empty. | Create the turn actions and play Shuffle. | Returns `CONTINUE_TURN` with no revealed cards. Shuffle is discarded, Player 1 remains current, and the deck remains empty. | :white_check_mark: |
| TEF-15 | Two active players exist. Player 1 holds Time Reversal. The deck contains Attack, Skip, Favor, and Defuse from top to bottom. | Create the turn actions and play Time Reversal. | Returns `CONTINUE_TURN` and reveals Favor, Skip, and Attack. Time Reversal is discarded, Player 1 remains current, and the deck becomes `[FAVOR, SKIP, ATTACK, DEFUSE]`. | :white_check_mark: |
| TEF-16 | Two active players exist. Player 1 holds Time Reversal and the deck is empty. | Create the turn actions and play Time Reversal. | Returns `CONTINUE_TURN` with no revealed cards. Time Reversal is discarded, Player 1 remains current, and the deck remains empty. | :white_check_mark: |

The factory owns one discard pile and one resolver per game. The same discard
pile is supplied to both the resolver and `TurnEngine`. Registration tests use
the returned `TurnActions` interface and observable state rather than inspecting
the internal effect map.

## Method under test: `create(GameState state, RandomSource random)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| TEF-04 | Two active players exist and the current player holds a matching Cat Card pair. | Valid game state and a fixed selection source returning `1` | Creates an engine whose pair play transfers the target's second card, keeps the current turn, and discards the pair. W9-IT05 covers each Cat Card type. | :white_check_mark: |
| TEF-05 | No engine exists. | `state = null`; valid selection source | Throws `NullPointerException` with `"Game state must not be null."`. | :white_check_mark: |
| TEF-06 | No engine exists. | A valid game state; `random = null` | Throws `NullPointerException` with `"Random source must not be null."`. | :white_check_mark: |
| TEF-13 | Three active players exist. Player 1 holds `[CAT_TAX, SKIP]`, Player 2 holds `[ATTACK, DEFUSE, SHUFFLE]` and Player 3 holds `[FAVOR]`. | Valid game state and a fixed random source returning `1`; play Cat Tax. | Returns `CONTINUE_TURN` revealing the collected `[DEFUSE]`. Player 1 holds `[SKIP, DEFUSE]`, Player 2 holds `[ATTACK, SHUFFLE]`, Player 3 is unchanged, Cat Tax is discarded and Player 1 stays current. | :white_check_mark: |
| TEF-14 | Two active players exist. Player 1 holds `[CAT_TAX, SKIP]` and Player 2 holds `[ATTACK]`. | Valid game state and a fixed random source returning `0`; play Cat Tax. | Returns `REJECTED / PRECONDITION_NOT_MET`: no other player has more than the one card Player 1 would keep. Both hands are unchanged, nothing is discarded and Player 1 stays current. | :white_check_mark: |
