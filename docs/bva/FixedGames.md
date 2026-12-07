# BVA: FixedGames

`FixedGames` is a test fixture in `src/test/java/ui`. It names the fixed games
that `./gradlew runFixed` can start; each one is built with
`FixedGameStateBuilder`. Decks are written from top to bottom. How to use each
game for a manual check is in `docs/testing/fixed-games.md`.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| FG-01 | None | `names()`, `DEFAULT_NAME` | Returns `[defuse, sniff, cards, defuse-master]` in that order; the default is `defuse`. | :white_check_mark: |
| FG-02 | None | `create("defuse")` | Ada `[DEFUSE, SKIP, ATTACK]` is current, Bo holds `[SKIP, TACOCAT]` (no Defuse), and the deck is `[EXPLODING_KITTEN, CATTERMELON, BEARD_CAT]`. | :white_check_mark: |
| FG-03 | None | `create("sniff")` | Ada `[SNIFF_TEST, SKIP]` is current, Bo holds `[SKIP]`, and the deck is `[EXPLODING_KITTEN, TACOCAT, CATTERMELON]`. | :white_check_mark: |
| FG-04 | None | `create("cards")` | Ada `[ATTACK, SKIP, FAVOR, SNIFF_TEST, TACOCAT, TACOCAT, DEFUSE]` is current, Bo holds `[CATTERMELON, BEARD_CAT, SKIP]`, Cy is eliminated, and the deck is `[TACOCAT, EXPLODING_KITTEN, SKIP, ATTACK, CATTERMELON, HAIRY_POTATO_CAT]`. | :white_check_mark: |
| FG-05 | None | `create("defuse-master")` | Ada holds `[DEFUSE, DEFUSE, DEFUSE, DEFUSE, SKIP]`, Bo holds `[SKIP]`, and the deck is `[EXPLODING_KITTEN, TACOCAT, CATTERMELON, BEARD_CAT, HAIRY_POTATO_CAT]`. | :white_check_mark: |
| FG-06 | None | `create("nope")` | Throws `IllegalArgumentException` with `"Unknown fixed game \"nope\". Choose one of: defuse, sniff, cards, defuse-master."`. | :white_check_mark: |
| FG-07 | `create("defuse")` was called and a card was drawn from that game. | `create("defuse")` again | Returns a new game whose deck still has 3 cards with the Kitten on top, so every run starts the same way. | :white_check_mark: |

## Method under test: `FixedGameOptions.parse(List<String> args, List<Language> languages)`

Reads `./gradlew runFixed --args="<game> [language]"`. The languages are the
ones on the setup screen (`en`, `zh-CN`).

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| FGO-01 | None | `[]` | Game `defuse`; no language, so the default language stays. | :white_check_mark: |
| FGO-02 | None | `["sniff"]` | Game `sniff`; no language. | :white_check_mark: |
| FGO-03 | None | `["sniff", "zh-CN"]` | Game `sniff`; language `zh-CN`. | :white_check_mark: |
| FGO-04 | None | `["sniff", "fr"]` | Throws `IllegalArgumentException` with `"Unknown language \"fr\". Choose one of: en, zh-CN."`. | :white_check_mark: |
| FGO-05 | None | `["nope"]` | Throws the `FixedGames` unknown-game message (FG-06) before any window opens. | :white_check_mark: |
| FGO-06 | None | `["sniff", "en", "extra"]` | Throws `IllegalArgumentException` with `"Usage: ./gradlew runFixed --args=\"<game> [language]\""`. | :white_check_mark: |
