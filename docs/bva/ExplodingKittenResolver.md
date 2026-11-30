# ExplodingKittenResolver BVA

## Public Methods

| Method | Purpose |
|---|---|
| `ExplodingKittenResolver(DiscardPile discardPile)` | Creates a resolver that uses the game's shared discard pile. Rejects `null`. |
| `begin(Player player, Card kitten)` | Called when a player draws an Exploding Kitten. Returns `DEFUSE_POSITION_REQUIRED` if the player has a Defuse; otherwise discards the Kitten and the player's hand, eliminates the player, and returns `PLAYER_ELIMINATED`. |
| `defuse(Player player, Card kitten, Deck deck, int position)` | Checks the position first, then the Defuse. On success, discards one Defuse, inserts the Kitten at `position` (0 = top, `deck.size()` = bottom), and returns `DEFUSED`. On failure, nothing changes. |

## Test Cases

### Method under test: `ExplodingKittenResolver(DiscardPile discardPile)`

| Test Case | Input | Expected output | Implemented? |
|---|---|---|---|
| EKR-01: Valid discard pile | empty `DiscardPile` | Resolver is created | :white_check_mark: |
| EKR-02: Null discard pile | `null` | Throws `NullPointerException` | :white_check_mark: |

### Method under test: `begin(Player player, Card kitten)`

| Test Case | State: player hand | Input | Expected output | Implemented? |
|---|---|---|---|---|
| EKR-03: Player has one Defuse | `[DEFUSE]` | Kitten | `DEFUSE_POSITION_REQUIRED`; hand unchanged; not eliminated; discard size 0 | :white_check_mark: |
| EKR-04: Player has two Defuses | `[DEFUSE, DEFUSE]` | Kitten | `DEFUSE_POSITION_REQUIRED`; no Defuse used | :white_check_mark: |
| EKR-05: No Defuse, empty hand | `[]` | Kitten | `PLAYER_ELIMINATED`; eliminated; discard size 1 | :white_check_mark: |
| EKR-06: No Defuse, three cards | `[SKIP, ATTACK, TACOCAT]` | Kitten | `PLAYER_ELIMINATED`; hand empty; eliminated; discard size 4 | :white_check_mark: |
| EKR-07: Null player | — | `player = null` | Throws `NullPointerException` | :white_check_mark: |
| EKR-08: Null kitten | `[DEFUSE]` | `kitten = null` | Throws `NullPointerException`; state unchanged | :white_check_mark: |
| EKR-09: Card is not a Kitten | `[]` | `SKIP` card | Throws `IllegalArgumentException`; not eliminated; discard size 0 | :white_check_mark: |

### Method under test: `defuse(Player player, Card kitten, Deck deck, int position)`

| Test Case | State: hand / deck | Input: `position` | Expected output | Implemented? |
|---|---|---|---|---|
| EKR-10: Insert at top | `[DEFUSE]` / 3 cards | `0` | `DEFUSED`; hand empty; discard size 1; deck size 4; top card is Kitten | :white_check_mark: |
| EKR-11: Insert at bottom | `[DEFUSE]` / 3 cards | `3` | `DEFUSED`; Kitten is the last card | :white_check_mark: |
| EKR-12: Insert in the middle | `[DEFUSE]` / 3 cards | `1` | `DEFUSED`; Kitten is the second card | :white_check_mark: |
| EKR-13: Empty deck, position 0 | `[DEFUSE]` / 0 cards | `0` | `DEFUSED`; deck size 1 | :white_check_mark: |
| EKR-14: Position just below range | `[DEFUSE]` / 3 cards | `-1` | `INVALID_POSITION`; hand, deck, and discard unchanged | :white_check_mark: |
| EKR-15: Position just above range | `[DEFUSE]` / 3 cards | `4` | `INVALID_POSITION`; nothing changes | :white_check_mark: |
| EKR-16: Empty deck, position 1 | `[DEFUSE]` / 0 cards | `1` | `INVALID_POSITION`; nothing changes | :white_check_mark: |
| EKR-17: No Defuse in hand | `[SKIP]` / 3 cards | `0` | `DEFUSE_NOT_FOUND`; nothing changes | :white_check_mark: |
| EKR-18: Two Defuses | `[DEFUSE, DEFUSE]` / 3 cards | `0` | `DEFUSED`; exactly one Defuse remains | :white_check_mark: |
| EKR-19: Invalid position and no Defuse | `[]` / 3 cards | `-1` | `INVALID_POSITION` (position is checked first) | :white_check_mark: |
| EKR-20: Null player | — | `0` | Throws `NullPointerException` | :white_check_mark: |
| EKR-21: Null kitten | `[DEFUSE]` / 3 cards | `0` | Throws `NullPointerException`; nothing changes | :white_check_mark: |
| EKR-22: Card is not a Kitten | `[DEFUSE]` / 3 cards | `0` | Throws `IllegalArgumentException`; nothing changes | :white_check_mark: |
| EKR-23: Null deck | `[DEFUSE]` | `0` | Throws `NullPointerException`; nothing changes | :white_check_mark: |