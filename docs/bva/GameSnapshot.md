# GameSnapshot BVA

## Method under test: `create(String currentPlayerName, List<CardType> currentPlayerHand, int deckSize, int discardPileSize, int alivePlayerCount, TurnPhase phase)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-01 | A valid game is in progress. | `"Player 1"`, `[ATTACK, DEFUSE]`, deck size `10`, discard size `0`, alive count `2`, `ACTIONS_ALLOWED` | Returns a snapshot containing exactly those values. | :white_check_mark: |
| GSP-02 | A valid game has no cards in the draw pile. | Deck size `0`; all other inputs valid | Returns a snapshot whose deck size is `0`. | :white_check_mark: |
| GSP-03 | No snapshot exists. | `currentPlayerName = null`; all other inputs valid | Throws `NullPointerException` with `"Current player name must not be null."`; no snapshot is created. | :white_check_mark: |
| GSP-04 | No snapshot exists. | `currentPlayerHand = null`; all other inputs valid | Throws `NullPointerException` with `"Current player hand must not be null."`; no snapshot is created. | :white_check_mark: |
| GSP-05 | No snapshot exists. | `currentPlayerHand` contains `null`; all other inputs valid | Throws `NullPointerException` with `"Current player hand must not contain null."`; no snapshot is created. | :white_check_mark: |
| GSP-06 | No snapshot exists. | `deckSize = -1`; all other inputs valid | Throws `IllegalArgumentException` with `"Deck size must not be negative."`; no snapshot is created. | :white_check_mark: |
| GSP-07 | No snapshot exists. | `discardPileSize = -1`; all other inputs valid | Throws `IllegalArgumentException` with `"Discard pile size must not be negative."`; no snapshot is created. | :white_check_mark: |
| GSP-08 | No snapshot exists. | `alivePlayerCount = -1`; all other inputs valid | Throws `IllegalArgumentException` with `"Alive player count must be at least 1."`; no snapshot is created. | :white_check_mark: |
| GSP-09 | No snapshot exists. | `alivePlayerCount = 0`; all other inputs valid | Throws `IllegalArgumentException` with `"Alive player count must be at least 1."`; no snapshot is created. | :white_check_mark: |
| GSP-10 | One player remains alive. | `alivePlayerCount = 1`; all other inputs valid | Returns a snapshot whose living-player count is `1`. | :white_check_mark: |
| GSP-11 | No snapshot exists. | `phase = null`; all other inputs valid | Throws `NullPointerException` with `"Turn phase must not be null."`; no snapshot is created. | :white_check_mark: |
| GSP-12 | A caller owns a mutable hand list. | A mutable hand containing `[ATTACK, DEFUSE]` | Later changes to the source list do not change the snapshot's hand. | :white_check_mark: |
| GSP-33 | A snapshot was created with `create(...)` in `ACTIONS_ALLOWED`. | None | Returns `1` remaining turn. | :white_check_mark: |
| GSP-34 | A snapshot was created with `create(...)` in `GAME_OVER`. | None | Returns `0` remaining turns and no winner seat, because the snapshot has no player list. | :white_check_mark: |
| GSP-35 | A snapshot was created with `create(...)` in `ACTIONS_ALLOWED`. | None | Returns no winner seat. | :white_check_mark: |

## Method under test: `getCurrentPlayerName()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-13 | A valid snapshot exists for Player 1. | None | Returns `"Player 1"` and never returns `null`. | implemented in GSP-01 |

## Method under test: `getCurrentPlayerHand()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-14 | A snapshot contains `[ATTACK, DEFUSE]`. | None | Returns `[ATTACK, DEFUSE]` in the same order. | implemented in GSP-01 |
| GSP-15 | A snapshot contains a hand. | Attempt to modify the returned list. | The modification is rejected with `UnsupportedOperationException`; the snapshot remains unchanged. | :white_check_mark: |

## Method under test: `getDeckSize()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-16 | A snapshot was created with deck size `10`. | None | Returns `10`. | implemented in GSP-01 |
| GSP-17 | A snapshot was created with deck size `0`. | None | Returns `0`. | implemented in GSP-02 |

## Method under test: `getDiscardPileSize()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-18 | A snapshot was created with discard-pile size `0`. | None | Returns `0`. | implemented in GSP-01 |
| GSP-23 | A snapshot was created with discard-pile size `3`. | None | Returns `3`. | :white_check_mark: |

## Method under test: `getAlivePlayerCount()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-19 | A snapshot was created with `2` living players. | None | Returns `2`. | implemented in GSP-01 |
| GSP-20 | A snapshot was created with `1` living player. | None | Returns `1`. | implemented in GSP-10 |

## Method under test: `getPhase()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-21 | A snapshot was created in `ACTIONS_ALLOWED`. | None | Returns `ACTIONS_ALLOWED` and never returns `null`. | implemented in GSP-01 |
| GSP-22 | A snapshot was created in `AWAITING_DEFUSE_POSITION`. | None | Returns `AWAITING_DEFUSE_POSITION`. | :white_check_mark: |

## Methods under test: `getPlayers()` and `getCurrentPlayerIndex()`

These cases use the local draft-engine baseline for controller integration.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-24 | Three seats exist and the middle player has been eliminated. An active player has already become current in seat `2`. | Read a gameplay snapshot from `TurnEngine`. | Returns player summaries in original seat order, including the eliminated seat, and reports current seat `2`. The list is immutable and its hand counts remain fixed when the live hands change. | :white_check_mark: |

## Methods under test: `getWinnerIndex()` and `getRemainingTurns()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-25 | The last opponent was eliminated and seat `1` is the winner. | Read a terminal snapshot from `TurnEngine`. | Winner seat is `1` and no turns remain. | :white_check_mark: |

## Method under test: `getTopDiscard()`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-26 | A snapshot was created with `create(...)` only. | None | Returns `Optional.empty()`. | :white_check_mark: |
| GSP-27 | Player 1 played Skip through `TurnEngine`; the discard pile was empty before. | Read the gameplay snapshot. | Returns `SKIP`. | :white_check_mark: |
| GSP-28 | A Defuse resolved a Kitten after Player 1 played Skip, so Defuse is the newest discard. | Read the gameplay snapshot. | Returns `DEFUSE`, the newest discard, not the earlier Skip. | :white_check_mark: |

## Method under test: `getWinReason()`

`WinReason` has two values: `LAST_SURVIVOR` (Original Edition rule) and
`DEFUSE_MASTER` (the team's additional win condition, see `docs/requirements/game-rules.md`).

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-29 | A snapshot was created with `create(...)` only. | None | Returns `Optional.empty()`. | :white_check_mark: |
| GSP-30 | The last opponent was eliminated through `TurnEngine`. | Read the terminal snapshot. | Returns `LAST_SURVIVOR`. | :white_check_mark: |
| GSP-31 | Player 1 completed a fourth Defuse through `TurnEngine`. | Read the terminal snapshot. | Returns `DEFUSE_MASTER`. | :white_check_mark: |
| GSP-32 | Player 1 completed a first Defuse; the game continues. | Read the gameplay snapshot. | Returns `Optional.empty()`. | :white_check_mark: |

## Method under test: `getPendingFavorTargetIndex()`

Present only while a Favor waits for its target (see `docs/design/card-action-contracts.md`).

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-36 | A snapshot in `AWAITING_FAVOR_GIFT` was given the pending Favor target seat `1`. | None | Returns `OptionalInt.of(1)`. | :white_check_mark: |
| GSP-37 | A snapshot was created with `create(...)` only. | None | Returns `OptionalInt.empty()`. | :white_check_mark: |

## Method under test: `getNopeResponderIndex()`

Present only while a Nope window waits for a player's answer (see `NopeWindow.md`).

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-38 | A snapshot in `AWAITING_NOPE` was given the Nope responder seat `1`. | None | Returns `OptionalInt.of(1)`; the pending Favor target stays empty. | :white_check_mark: |
| GSP-39 | A snapshot was created with `create(...)` only. | None | Returns `OptionalInt.empty()`. | :white_check_mark: |

## Method under test: `getNopeRound()`

The Nope holders still to answer in the current round, in the order they are asked; the first one is `getNopeResponderIndex()`.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| GSP-40 | A snapshot in `AWAITING_NOPE` was given the round `[2, 0]`. | None | Returns `[2, 0]`; `getNopeResponderIndex()` returns `2`. | :white_check_mark: |
| GSP-41 | A snapshot was created with `create(...)` only. | None | Returns an empty list. | :white_check_mark: |
| GSP-42 | A snapshot was given an empty pending Nope responder. | None | Returns an empty round; `getNopeResponderIndex()` is empty. | :white_check_mark: |
