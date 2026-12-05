# BVA: FixedGames

`FixedGames` is a test fixture in `src/test/java/ui`. It names the fixed games
that `./gradlew runFixed` can start; each one is built with
`FixedGameStateBuilder`. Decks are written from top to bottom. How to use each
game for a manual check is in `docs/testing/fixed-games.md`.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| FG-01 | None | `names()`, `DEFAULT_NAME` | Returns `[defuse, sniff, cards, defuse-master]` in that order; the default is `defuse`. | :white_check_mark: |
