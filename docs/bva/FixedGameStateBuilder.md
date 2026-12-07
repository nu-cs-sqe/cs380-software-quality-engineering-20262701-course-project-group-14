# BVA: FixedGameStateBuilder

`FixedGameStateBuilder` is a test fixture in `src/test/java/domain`. It builds a
`GameState` with chosen hands, eliminated seats, draw-pile order and current
player, for integration tests and for `./gradlew runFixed`. Decks are written
from top to bottom. Every `build()` creates new `Player` and `Card` objects.

## Methods under test: `player`, `eliminatedPlayer`, `deck`, `currentPlayer` and `build()`

Argument checks happen when the method is called (FGB-07, FGB-09 to FGB-11); seat checks happen in
`build()`, after all players are known (FGB-05, FGB-06, FGB-08).

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| FGB-01 | No game exists. | Players Ada `[SKIP, DEFUSE]` and Bo `[ATTACK]`; deck `[EXPLODING_KITTEN, TACOCAT]` | Two players in seat order with exactly those hands; Ada is current; the deck has 2 cards and draws the Kitten, then `TACOCAT`. | :white_check_mark: |
| FGB-02 | No game exists. | Players Ada `[SKIP]` and Bo `[]`; no deck given | The deck is empty and Bo has an empty hand. | :white_check_mark: |
| FGB-03 | No game exists. | Players Ada and Bo; current seat `1` | Bo is the current player. | :white_check_mark: |
| FGB-04 | No game exists. | Ada `[SKIP]`, eliminated Bo, Cy `[ATTACK]`; current seat `2` | Bo is eliminated with an empty hand, Ada is not eliminated, and Cy is current. | :white_check_mark: |
| FGB-05 | No game exists. | Players Ada and Bo; current seat `2` (one past the last seat) | Throws `IllegalStateException` with `"Current seat 2 must hold a player who is still in the game."`. | :white_check_mark: |
| FGB-06 | No game exists. | Ada, eliminated Bo, Cy; current seat `1` | Throws `IllegalStateException` with `"Current seat 1 must hold a player who is still in the game."`. | :white_check_mark: |
| FGB-07 | A builder with one player. | `currentPlayer(-1)` | Throws `IllegalArgumentException` with `"Seat must not be negative."`. | :white_check_mark: |
| FGB-08 | A builder with a deck and no players. | `build()` | Throws `IllegalStateException` with `"At least one player is required."`. | :white_check_mark: |
| FGB-09 | An empty builder. | `player(null, SKIP)` | Throws `NullPointerException` with `"Player name must not be null."`. | :white_check_mark: |
| FGB-10 | An empty builder. | `player("Ada", SKIP, null)` | Throws `NullPointerException` with `"Card type must not be null."`. | :white_check_mark: |
| FGB-11 | A builder with one player. | `deck(EXPLODING_KITTEN, null)` | Throws `NullPointerException` with `"Card type must not be null."`. | :white_check_mark: |
| FGB-12 | A builder with Ada `[SKIP]`, Bo `[]` and deck `[TACOCAT, ATTACK]`. | `build()` twice; draw from the first deck and give the first Bo a card | The second state has new player and card objects and still starts with Ada `[SKIP]`, Bo `[]` and deck `[TACOCAT, ATTACK]`. | :white_check_mark: |
