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
- `GamePlayController`: the draw status and play failure switches do not
  handle the values for actions that wait for a Nope response yet:
  `DrawStatus.REJECTED_PENDING_ACTION` and the `PlayFailure` values
  `ACTION_PENDING`, `NO_PENDING_ACTION`, `INVALID_RESPONDER` and
  `NOPE_NOT_FOUND`. For these values the `default` branch is reachable and
  throws `IllegalStateException`. No code on `main` returns them yet, so
  the tests do not cover these branches. They get cases when Nope is
  implemented.
- `NopeDecision`: the contract for Nope, which is not implemented yet. It
  is covered once Nope is implemented.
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
