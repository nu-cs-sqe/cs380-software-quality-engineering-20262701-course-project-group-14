# CatTaxEffect BVA

Original card proposal: `docs/design/original-card-cat-tax.md`.

Players A, B, C, and D sit in that turn order. Unless stated otherwise, A is the
current player and no player is eliminated. `TurnEngine` calls `canPlay` while
Cat Tax is still in the hand. It removes Cat Tax before calling `play`, so the
hands listed for `play` do not include it. The draw pile never changes.

## Constructor under test: `CatTaxEffect(List<Player>, RandomSource)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| CT-01 | No effect exists. | `players = null` | Throws `NullPointerException` with `"Players must not be null."` | :white_check_mark: |
| CT-02 | No effect exists. | `random = null` | Throws `NullPointerException` with `"Random source must not be null."` | :white_check_mark: |

## Method under test: `canPlay(Player, Deck)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| CT-03 | A holds `[CAT_TAX, SKIP]`; B and C each hold one card. | A and a valid deck | Returns `false`: no one has more than the one card A would have left. | :white_check_mark: |
| CT-04 | A holds `[CAT_TAX, SKIP]`; B holds two cards; C holds one card. | A and a valid deck | Returns `true`; all hands are unchanged. | :white_check_mark: |
| CT-05 | A holds only `[CAT_TAX]`; B has no cards. | A and a valid deck | Returns `false`. | :white_check_mark: |
| CT-06 | A holds only `[CAT_TAX]`; B holds one card. | A and a valid deck | Returns `true`. | :white_check_mark: |
| CT-07 | A holds `[CAT_TAX, SKIP]`; B is eliminated with three cards; C holds one card. | A and a valid deck | Returns `false`: B is ignored. | :white_check_mark: |
| CT-08 | A and B have no cards. | A and a valid deck | Returns `false`: A does not hold Cat Tax. | :white_check_mark: |
| CT-09 | A game exists. | `player = null` | Throws `NullPointerException` with `"Player must not be null."` | :white_check_mark: |
| CT-10 | A holds `[CAT_TAX]`; B holds one card. | `deck = null` | Throws `NullPointerException` with `"Deck must not be null."` | :white_check_mark: |
| CT-11 | A and B are in the game; another player holds `[CAT_TAX]`. | The other player and a valid deck | Throws `IllegalArgumentException` with `"Player must be in the game."` | :white_check_mark: |

## Method under test: `play(Player, Deck)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| CT-12 | A holds `[SKIP]`; B holds `[ATTACK, DEFUSE, NOPE]`; C holds `[FAVOR, SHUFFLE]`; the deck has one card. | Random index `1` | A holds `[SKIP, DEFUSE]`; B holds `[ATTACK, NOPE]`; C and the deck are unchanged. The outcome does not end the turn and reveals the collected `[DEFUSE]` to A. | :white_check_mark: |
| CT-13 | A, B, and C hold one, two, and three cards. | Random index `0` | C pays because C has the most cards; B is unchanged. | :white_check_mark: |
| CT-14 | A, B, C, and D hold one, two, four, and four cards. | Random index `0` | Only C pays: C comes before D in turn order. | :white_check_mark: |
| CT-15 | B is the current player. A, B, C, and D hold three, one, one, and three cards. | Random index `0` | Only D pays: D comes before A in turn order after B. | :white_check_mark: |
| CT-16 | D is the current player. A, B, C, and D hold three, three, one, and one cards. | Random index `0` | Only A pays: turn order wraps from D to A. | :white_check_mark: |
| CT-17 | A holds one card; B is eliminated with three cards; C holds two cards. | Random index `0` | C pays; B is unchanged. | :white_check_mark: |
| CT-18 | A holds `[SKIP]`; B holds `[ATTACK, DEFUSE, NOPE]`. | First random index, `0` | A takes `ATTACK`; B holds `[DEFUSE, NOPE]`. | :white_check_mark: |
| CT-19 | A holds `[SKIP]`; B holds `[ATTACK, DEFUSE, NOPE]`. | Last random index, `bound - 1` | A takes `NOPE`; B holds `[ATTACK, DEFUSE]`. | :white_check_mark: |
| CT-20 | A has no cards; B holds `[SKIP, ATTACK, SKIP]`. | Random index `2` | A has one Skip; B has one Attack and one Skip. No card object is in both hands. | :white_check_mark: |
| CT-21 | A and B each hold one card. | A and a valid deck | No card moves and the random source is not used. The outcome does not end the turn and reveals no cards. | :white_check_mark: |
| CT-22 | A has no cards; B holds one card. | Random index `0` | A holds B's card; B has no cards. | :white_check_mark: |
| CT-23 | A game exists. | `player = null` | Throws `NullPointerException` with `"Player must not be null."`; no card moves. | :white_check_mark: |
| CT-24 | A has no cards; B holds one card. | `deck = null` | Throws `NullPointerException` with `"Deck must not be null."`; no card moves. | :white_check_mark: |
| CT-25 | A and B are in the game and B holds one card; another player has no cards. | The other player and a valid deck | Throws `IllegalArgumentException` with `"Player must be in the game."`; no card moves. | :white_check_mark: |
