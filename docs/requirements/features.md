# Features for Integration Testing

| ID | Feature | Test class |
|---|---|---|
| F1 | Game Setup | GameSetupIntegrationTest |
| F2 | One Complete Turn | F2Tests — F2-01 and F2-02 implemented |
| F3 | Exploding Kitten and Defuse | KittenDefuseIntegrationTests — W9-IT02 and W9-IT03 implemented |
| F4 | Time Reversal Original Card | TimeReversalGameplayIntegrationTests — TR-IT01 implemented |
| F5 | Shuffle and See the Future | ShuffleSeeTheFutureIntegrationTests — W9-IT06 implemented; see `docs/testing/shuffle-see-the-future-integration.md` |
| F6 | Nope | NopeIntegrationTests — W9-IT08 implemented; see `docs/testing/nope-integration.md` |

## F2 — One Complete Turn

Integrates TurnEngine, GameState, Player and Deck.

### F2-01 — Draw an ordinary card

- Given two living players each hold 8 cards, Player 1 is current,
  and the deck contains [SKIP, SHUFFLE] with SKIP on top.
- When Player 1 draws once.
- Then Player 1 receives SKIP and holds 9 cards.
- And Player 2's hand stays unchanged and Player 2 becomes current.
- And only SHUFFLE remains in the deck, the discard pile stays empty,
  and the phase remains ACTIONS_ALLOWED.

Further turn scenarios will be added under F2.
F2-01 uses real turn state, players, deck and discard pile.
The Exploding Kitten resolver is not exercised by this scenario; see F3.

### F2-02 — Play Skip

- Given two living players each hold 8 cards, Player 1 is current,
  and Player 1's first card is SKIP.
- And the deck contains [ATTACK, SHUFFLE], the discard pile is empty,
  and SkipEffect is registered.
- When Player 1 plays the first card.
- Then SKIP leaves Player 1's hand and enters the discard pile.
- And Player 2 becomes current with an unchanged hand.
- And the deck remains unchanged.
```

### Gameplay startup coverage

GamePlayStartupTests verifies initialization, ordinary drawing, Skip registration and invalid startup arguments through MainApp.startGameplay.

The tests use the real controller, engine and ordinary-turn domain implementations with a recording view. The Exploding Kitten resolver is not exercised by these scenarios; see F3.
```

## F3 — Exploding Kitten and Defuse

Integrates GamePlayController, TurnEngine (created by TurnEngineFactory),
the real ExplodingKittenResolver, GameState, Player, Deck and DiscardPile.
A recording view stands in for the JavaFX screen: it answers the Defuse
position dialog with scripted choices and records messages and snapshots.
The IDs come from the Integration Testing Plan (#62).

### W9-IT02 — Elimination ends the game and locks it

- Given two living players, Player 1 is current and holds only SKIP
  (no Defuse), Player 2 holds ATTACK,
  and the deck contains [EXPLODING_KITTEN, TACOCAT] with the Kitten on top.
- When Player 1 asks to return to setup before the game is over.
- Then nothing happens.
- When Player 1 draws.
- Then Player 1 is eliminated and their SKIP and the Kitten enter the
  discard pile; the phase is GAME_OVER and Player 2 (seat 1) is the winner.
- When a player then tries to draw, play a card and choose a Defuse position.
- Then each action is rejected with a message, and the hands, deck,
  discard pile and winner stay unchanged.
- When the player returns to setup.
- Then the return action runs once, and a new two-player game starts with
  eight cards per player in the ACTIONS_ALLOWED phase.

### W9-IT03 — Defuse with the Kitten as the only card in the deck

- Given two living players, Player 1 is current and holds [DEFUSE, SKIP],
  Player 2 holds ATTACK, and the deck contains only EXPLODING_KITTEN.
- When Player 1 draws and closes the Defuse position dialog.
- Then the dialog offers positions 0 to 0, the phase is
  AWAITING_DEFUSE_POSITION, and nothing else changes.
- When Player 1 tries to draw again or play SKIP.
- Then both are rejected because the Defuse must be resolved first.
- When Player 1 reopens the dialog and chooses position 1 (one past the bottom).
- Then the position is rejected and nothing changes.
- When Player 1 reopens the dialog and chooses position 0.
- Then the Defuse leaves Player 1's hand and enters the discard pile, the
  Kitten is the only card in the deck, Player 1 keeps SKIP, and Player 2
  becomes current in the ACTIONS_ALLOWED phase.

## F4 — Time Reversal Original Card

Integrates GamePlayController, TurnEngineFactory, TurnEngine,
TimeReversalEffect, Deck, DiscardPile, GameState and a recording view.

### TR-IT01 — Play Time Reversal through the gameplay controller

- Given Player 1 holds Time Reversal followed by Shuffle, Player 2 holds Attack,
  and the deck contains `[ATTACK, SKIP, FAVOR, DEFUSE]` from top to bottom.
- When Player 1 plays Time Reversal through the gameplay controller.
- Then the deck becomes `[FAVOR, SKIP, ATTACK, DEFUSE]`.
- And the private preview shows `[FAVOR, SKIP, ATTACK]`.
- And Time Reversal leaves Player 1's hand and becomes the top discard.
- And Player 1 remains current with one remaining turn in `ACTIONS_ALLOWED`.