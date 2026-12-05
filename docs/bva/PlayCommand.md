# PlayCommand BVA

`PlayCommand` validates only the non-negative shape of a selection. It does
not inspect a hand or game state. `TurnEngine` is responsible for bounds,
distinct pair and triple indices, matching card types, and legal targets.

## Method under test: `single(int handIndex)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| PC-01 | No command exists. | `handIndex = 0` | Creates a command with first index `0`, no second index, and no target. | :white_check_mark: |
| PC-02 | No command exists. | `handIndex = 4` | Creates a command preserving first index `4`, with no second index and no target. | :white_check_mark: |
| PC-03 | No command exists. | `handIndex = -1` | Throws `IllegalArgumentException` with `"Hand index must not be negative."`; no command is created. | :white_check_mark: |

## Method under test: `targeted(int handIndex, int targetPlayerIndex)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| PC-04 | No command exists. | `handIndex = 0`, `targetPlayerIndex = 0` | Creates a command with first index `0`, no second index, and target seat `0`. | :white_check_mark: |
| PC-05 | No command exists. | `handIndex = 3`, `targetPlayerIndex = 2` | Creates a command preserving first index `3` and target seat `2`, with no second index. | :white_check_mark: |
| PC-06 | No command exists. | `handIndex = -1`, `targetPlayerIndex = 0` | Throws `IllegalArgumentException` with `"Hand index must not be negative."`; no command is created. | :white_check_mark: |
| PC-07 | No command exists. | `handIndex = 0`, `targetPlayerIndex = -1` | Throws `IllegalArgumentException` with `"Target player index must not be negative."`; no command is created. | :white_check_mark: |

## Method under test: `pair(int firstHandIndex, int secondHandIndex, int targetPlayerIndex)`

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| PC-08 | No command exists. | `firstHandIndex = 0`, `secondHandIndex = 1`, `targetPlayerIndex = 2` | Creates a command preserving both hand indices and target seat `2`. | :white_check_mark: |
| PC-09 | No command exists. | `firstHandIndex = 4`, `secondHandIndex = 1`, `targetPlayerIndex = 0` | Preserves the original index order; removal order is a later engine responsibility. | :white_check_mark: |
| PC-10 | No command exists. | `firstHandIndex = 1`, `secondHandIndex = 1`, `targetPlayerIndex = 0` | Creates the command; the engine later rejects the duplicate selection atomically. | :white_check_mark: |
| PC-11 | No command exists. | `firstHandIndex = -1`, `secondHandIndex = 0`, `targetPlayerIndex = 0` | Throws `IllegalArgumentException` with `"Hand index must not be negative."`; no command is created. | :white_check_mark: |
| PC-12 | No command exists. | `firstHandIndex = 0`, `secondHandIndex = -1`, `targetPlayerIndex = 0` | Throws `IllegalArgumentException` with `"Second hand index must not be negative."`; no command is created. | :white_check_mark: |
| PC-13 | No command exists. | `firstHandIndex = 0`, `secondHandIndex = 1`, `targetPlayerIndex = -1` | Throws `IllegalArgumentException` with `"Target player index must not be negative."`; no command is created. | :white_check_mark: |
| PC-14 | No command exists. | `firstHandIndex = 1`, `secondHandIndex = 0`, `targetPlayerIndex = 0` | Creates the command; `0` is the smallest valid second hand index. | :white_check_mark: |

## Method under test: `triple(int firstHandIndex, int secondHandIndex, int thirdHandIndex, int targetPlayerIndex, CardType requestedCard)`

Three of a kind: three cards with the same title, a target seat and the card
the player names. `TurnEngine` checks the cards and the target.

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| PC-15 | No command exists. | `triple(0, 1, 2, 1, DEFUSE)` | Creates a command with hand indices `0`, `1`, `2`, target seat `1` and requested card `DEFUSE`. | :white_check_mark: |
| PC-16 | No command exists. | `single(0)` | The command has no third hand index and no requested card; `pair` and `targeted` commands behave the same. | :white_check_mark: |
| PC-17 | No command exists. | `triple(0, 1, -1, 1, DEFUSE)` | Throws `IllegalArgumentException` with `"Third hand index must not be negative."`; no command is created. | :white_check_mark: |
| PC-18 | No command exists. | `triple(0, 1, 2, 1, null)` | Throws `NullPointerException` with `"Requested card must not be null."`; no command is created. | :white_check_mark: |
| PC-19 | No command exists. | `triple(1, 1, 0, 2, NOPE)` | Creates the command; `0` is a valid third index and the engine later rejects the duplicate indices. | :white_check_mark: |
| PC-20 | No command exists. | `triple(-1, 1, 2, 1, DEFUSE)` | Throws `IllegalArgumentException` with `"Hand index must not be negative."`; no command is created. | :white_check_mark: |
| PC-21 | No command exists. | `triple(0, -1, 2, 1, DEFUSE)` | Throws `IllegalArgumentException` with `"Second hand index must not be negative."`; no command is created. | :white_check_mark: |
| PC-22 | No command exists. | `triple(0, 1, 2, -1, DEFUSE)` | Throws `IllegalArgumentException` with `"Target player index must not be negative."`; no command is created. | :white_check_mark: |

## Getter coverage

| Public method | Covered by |
|---|---|
| `getFirstHandIndex()` | PC-01, PC-02, PC-04, PC-05, PC-08, PC-09, PC-10 |
| `getSecondHandIndex()` | PC-01, PC-02, PC-04, PC-05, PC-08, PC-09, PC-10 |
| `getTargetPlayerIndex()` | PC-01, PC-02, PC-04, PC-05, PC-08, PC-09, PC-10 |
| `getThirdHandIndex()` | PC-15, PC-16, PC-19 |
| `getRequestedCard()` | PC-15, PC-16 |
