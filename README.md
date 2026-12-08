# EXPLODING KITTEN ฅ^•ﻌ•^ฅ

[![Gradle Build](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/actions/workflows/main.yml/badge.svg?branch=main)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/actions/workflows/main.yml)

## Contributors
- Sifan Liu
- Qingyang Xu
- Xiaoyi Wang

## Dependencies
- JDK 11
- JUnit 5.10
- Gradle 8.10

## Running the Game
```bash
./gradlew run
```
JavaFX is downloaded by the Gradle plugin; only JDK 11 needs to be installed.

## How to Play
1. Choose a language and enter the number of players (2–5), then press
   **Start Game**.
2. Enter each player's name (up to 12 characters; an empty field uses the
   default name) and click a cat face to choose another one. Press **Begin**.
3. Players share one computer and take turns. On your turn, play any number of
   cards from your hand (click a card, or use the arrow keys and Enter), then
   draw a card to end the turn. A handoff screen then hides the table until the
   next player presses Ready, so pass the computer before pressing it.
4. Drawing an Exploding Kitten eliminates you unless you hold a Defuse: then
   you choose where the Kitten goes back into the draw pile.
5. **Playing a Nope:** when someone plays an action card or a combo and
   another player holds a Nope, one question lists everyone who holds one:
   click **<name>: Nope!**, or **Nobody** (Esc also means nobody). After a
   Nope, a new question asks the others, including the player who played the
   card, whether to answer it with their own Nope. An odd number of Nopes
   cancels the card; it stays in the discard pile and the turn continues. On
   this shared screen the question shows who holds a Nope; the player who
   played the card is never asked about their own card.
   Rules and BVA: `docs/bva/NopeWindow.md`.

## Cards
| Card | Effect | Status |
|---|---|---|
| Exploding Kitten | Eliminates the player who draws it, unless they defuse it. | Done |
| Defuse | Saves you from an Exploding Kitten; you put the Kitten back anywhere in the draw pile. | Done |
| Attack | Ends your turn without drawing; the next player takes two turns. | Done |
| Skip | Ends your turn without drawing. | Done |
| Cat Cards (5 kinds) | Play two matching Cat Cards to take a random card from another player. | Done |
| Sniff Test (original) | See below. | Done; 4 copies are added to the draw pile at setup |
| Cat Tax (original) | The other active player with the most cards gives you one random card; see `docs/design/original-card-cat-tax.md`. | Done; 4 copies are added to the draw pile at setup |
| Time Reversal (original) | Reverse and privately reveal up to the top three cards of the draw pile; the turn continues. | Done; four copies are added after dealing |
| See the Future | Privately look at the top three cards of the draw pile. | Done |
| Shuffle | Shuffle the draw pile. | Done |
| Favor | Choose another player; they give you one card of their choice. | Done |
| Nope | Cancel another player's action card or combo; a Nope can cancel a Nope. Not for Exploding Kittens or Defuse. | Done; see "Playing a Nope" below |

## Win Conditions
- **Last cat standing** (Original Edition): the last player who has not
  exploded wins.
- **Defuse Master** (our additional rule): the first player to complete four
  successful Defuses wins immediately.

Whichever condition is met first ends the game. The rules are in
`docs/requirements/game-rules.md`.

## Special Combos
- **Three of a kind** (Original Edition): play any three cards with the same
  title, pick another player and name a card. If they have that card, they
  must give one to you; otherwise you get nothing. The cards' own effects are
  ignored and your turn continues. In the game, click one of the cards: the
  other cards with that title light up. Click them to add them (click again to
  remove one), then click the raised card or press Enter; Esc cancels. With
  three or more Cat Cards of one kind, picking two plays a pair. BVA:
  `docs/bva/ThreeOfAKind.md`.
- **Pair**: two matching Cat Cards steal a random card (see Cards). The
  rulebook also allows a pair of any two cards with the same title; we keep
  pairs to Cat Cards.
- "Five different cards" is not part of the 2022 Original Edition rulebook,
  so the game does not offer it.

## Original Card: Sniff Test
The current player sniffs the top card of the draw pile. If it is an Exploding
Kitten, the Kitten moves to the bottom of the draw pile; otherwise nothing
changes. Only the current player sees the sniffed card, and the turn continues.
Design notes: `docs/design/original-card-sniff-test.md`.

## Testing and Quality Reports
| Command | What it does | Report |
|---|---|---|
| `./gradlew test` | Unit and integration tests | `build/reports/tests/test/index.html` |
| `CS380_RUN_JAVAFX_SMOKE=1 ./gradlew test` | Also runs the JavaFX smoke tests (opens real windows) | same |
| `./gradlew runFixed --args="<game> [language]"` | Opens the game on a fixed game for manual checks: `defuse`, `sniff`, `cards`, `defuse-master` | `docs/testing/fixed-games.md` |
| `./gradlew jacocoTestReport` | Code coverage | `build/reports/jacoco/test/html/index.html` |
| `./gradlew pitest` | Mutation testing of `domain`, `controller` and `localization` | `build/reports/pitest/index.html` |
| `./gradlew build` | Everything CI runs on pull requests | — |

Every tested class has a boundary value analysis table in `docs/bva/`; test
cases are named after its IDs (for example `TE-DM-01`). End-of-game scenarios
are listed in `docs/bva/EndGameScenarios.md`.

## Project Structure
| Package | Responsibility |
|---|---|
| `domain` | Game rules: cards, deck, players, turn engine, card effects |
| `controller` | Setup and gameplay controllers; talk to views through view ports |
| `ui` | JavaFX views, pixel art and the `MainApp` entry point |
| `localization` | Languages and translated texts (`src/main/resources/i18n/`) |

## Languages
English (default) and Simplified Chinese, chosen on the setup screen. See
`docs/design/i18n-plan.md` for how to add a language.

## Third-party assets
- [Ark Pixel Font](https://github.com/TakWolf/ark-pixel-font) 12px proportional
  (Simplified Chinese) by TakWolf, licensed under the SIL Open Font License 1.1
  (`src/main/resources/fonts/ark-pixel-OFL.txt`). Used to draw Chinese text in
  the game's pixel style.

## Exceptions
### Code Coverage
- `ui` package: JavaFX views are not unit tested. They are exercised by
  the opt-in smoke tests (`CS380_RUN_JAVAFX_SMOKE=1 ./gradlew test`) and
  checked by hand; controller logic is tested through view ports.
- `GamePlayController`: the `default` branch of the Defuse result switch
  is unreachable, because every `DefuseResult` value has its own case. It
  throws `IllegalStateException` as a guard for new enum values.
- `GamePlayController`: the play failure switch does not handle
  `PlayFailure.NOPE_NOT_FOUND`. For this value the `default` branch is
  reachable and throws `IllegalStateException`, but the engine never returns
  it: only players who hold a Nope are asked, so the tests do not cover this
  branch. The draw status switch's `default` branch is unreachable,
  because every `DrawStatus` value has its own case.
### Mutation Testing
- PIT targets `domain`, `controller` and `localization`; enums without
  behavior are excluded (see `build.gradle.kts`).
- `GameSetupController`: the two "removed call to `Deck::shuffle`"
  mutants in game setup survive. The controller creates its own `Deck`,
  so a test cannot control the random order; the tests check card counts,
  hands and Defuse placement instead, which shuffling does not change.
- `GameState.advanceCurrentPlayer`: one mutant times out (the negated loop
  condition never finds the next player). PIT counts a timeout as detected.
### Others
- `GameSetupController` does not have isolated unit tests and is
  covered by integration tests only. See the Week 6 Instructor
  Code Review Feedback for details.
- `LanguageCatalog.load`: the `IOException` handler is not covered by
  tests. The language files are bundled resources, so reading them does not
  fail in a test; a missing file is covered.
