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

## Exceptions
### Code Coverage
- `ui` package: JavaFX views are not unit tested. They are exercised by
  the opt-in smoke tests (`CS380_RUN_JAVAFX_SMOKE=1 ./gradlew test`) and
  checked by hand; controller logic is tested through view ports.
- `GamePlayController`: the `default` branch of the Defuse result switch
  is unreachable, because every `DefuseResult` value has its own case. It
  throws `IllegalStateException` as a guard for new enum values.
- `GamePlayController`: the draw status and play failure switches do not
  handle every enum value yet. The values added with the Week 9 card
  action contracts (#45) have no case: `DrawStatus.REJECTED_PENDING_ACTION`
  and `GAME_OVER`, and the `PlayFailure` values for game over, Cat Card
  targets, pending actions and Nope. For these values the `default` branch
  is reachable and throws `IllegalStateException`. No code on `main`
  returns them yet, so the tests do not cover these branches. The
  turn-engine pull requests (#33 and the ones stacked on it) add the
  game-over and Cat Card cases; the pending-action and Nope values get
  cases when Nope is implemented.
- `NopeDecision` and `ExplosionOutcome`: contracts for Nope and the
  Exploding Kitten resolver, which are not on `main` yet. They are covered
  once those features merge.
### Mutation Testing
- PIT targets `domain` and `controller`; enums without behavior are excluded
  (see `build.gradle.kts`).
- `GameSetupController.startGame`: the two "removed call to
  `Deck::shuffle`" mutants survive. The controller creates its own `Deck`,
  so a test cannot control the random order; the tests check card counts,
  hands and Defuse placement instead, which shuffling does not change.
- `GameState.advanceCurrentPlayer`: one mutant times out (the negated loop
  condition never finds the next player). PIT counts a timeout as detected.
### Others
- `GameSetupController` does not have isolated unit tests and is
  covered by integration tests only. See the Week 6 Instructor
  Code Review Feedback for details.
