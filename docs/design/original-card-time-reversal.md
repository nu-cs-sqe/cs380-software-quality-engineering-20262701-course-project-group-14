# Original Card Proposal: Time Reversal

> Status: Implemented by Sifan Liu; deck composition remains open to team review.
## Card

| Field         | Value                                                         |
|---------------|---------------------------------------------------------------|
| Name          | Time Reversal                                                 |
| `CardType`    | `TIME_REVERSAL`                                               |
| Kind          | Single action card; no target and no additional player choice |
| Ends the turn | No                                                            |

**Effect.** Reverse the order of up to the top three cards in the draw pile and
show the resulting order only to the current player. If fewer than three cards
remain, reverse all remaining cards. The current player's turn continues.

## Why this card

- See the Future reveals information without changing the draw pile, while
  Shuffle changes the whole pile unpredictably. Time Reversal provides a
  smaller and deterministic form of control: it changes only the next three
  cards and tells the current player exactly what the new order is.
- It does not add, remove or replace any card. Exploding Kittens and other
  important cards remain in the game, but their short-term order may change.
- Its result is deterministic, making it possible to test exact card identities,
  deck order and state preservation without relying on probability.

## Play conditions

- Time Reversal can be played only in `ACTIONS_ALLOWED`.
- As with other action cards, `TurnEngine` rejects it while a Defuse position,
  Favor gift or Nope response is pending, and after the game is over.
- It can be played with any draw-pile size, including an empty pile. With zero
  or one remaining card, the draw pile is unchanged, but the card is still
  played and discarded.

## Player choices

None. The player only decides whether to play Time Reversal.

## State changes

| Draw pile before (top → bottom) | Draw pile after            | Shown to the current player |
|---------------------------------|----------------------------|-----------------------------|
| `[ATTACK, SKIP, FAVOR, x]`      | `[FAVOR, SKIP, ATTACK, x]` | `[FAVOR, SKIP, ATTACK]`     |
| `[ATTACK, SKIP]`                | `[SKIP, ATTACK]`           | `[SKIP, ATTACK]`            |
| `[ATTACK]`                      | unchanged                  | `[ATTACK]`                  |
| `[]`                            | unchanged                  | nothing                     |

In every successful play:

- Time Reversal goes to the discard pile.
- The current player and remaining number of turns do not change.
- The player's other cards and all player states remain unchanged.
- The draw-pile size and card identities remain unchanged.
- Only the order of up to the top three cards may change.
- Cards below the first three positions remain in their original order.

## Nope
The following describes the proposed interaction; Nope is not implemented yet. The following describes the proposed interaction; Nope is not implemented yet.
Time Reversal can be Noped like other action cards. The played Time Reversal
remains in the discard pile, but the draw pile is not reversed and no cards are
shown. If an even number of Nope cards restores the effect, Time Reversal
resolves once after the response window closes.

## Examples

- **Success:** Player 1 holds Time Reversal. The draw pile is
  `[ATTACK, SKIP, FAVOR, EXPLODING_KITTEN]`. Player 1 plays Time Reversal. The
  pile becomes `[FAVOR, SKIP, ATTACK, EXPLODING_KITTEN]`, and Player 1 sees
  `[FAVOR, SKIP, ATTACK]`. Player 1 remains current and must still complete the
  turn.
- **Two-card boundary:** The draw pile is `[EXPLODING_KITTEN, DEFUSE]`. After
  Time Reversal, it becomes `[DEFUSE, EXPLODING_KITTEN]`. Both cards remain the
  same objects, and the player sees both in the new order.
- **One-card boundary:** The draw pile contains only `[EXPLODING_KITTEN]`.
  Reversing one card leaves the pile unchanged. The player sees the Kitten and
  remains the current player.
- **Empty boundary:** The draw pile is empty. Time Reversal is discarded,
  nothing is shown, the pile remains empty and the current turn continues.

## Deck composition

The standard deck built by `Deck()` remains the 56-card Original Edition deck.
`TIME_REVERSAL` is listed in `Deck.ORIGINAL_CARDS`, so the constructor does not
include it automatically.

During game setup, four Time Reversal cards are added after the starting hands
are dealt and before the final shuffle. Their number and the shared original-card
deck recipe remain open to team review.

## Implementation outline

- Add `TIME_REVERSAL` to `CardType` and `Deck.ORIGINAL_CARDS`.
- Add `Deck.reverseTop(int count)`.
    - A negative count throws `IllegalArgumentException`.
    - A count of zero changes nothing.
    - A count greater than the deck size reverses all available cards.
    - The operation preserves card identities and deck size.
- Implement `TimeReversalEffect implements CardEffect`.
- `TimeReversalEffect.play(...)` reverses up to three cards and returns the new
  top-to-bottom order through `EffectOutcome.getRevealedCards()`.
- Reuse the existing reveal path in `GamePlayController` and
  `GamePlayViewPort.showFutureCards(...)`; no new player-selection interface is
  required.
- Add a Time Reversal card face, icon and localized name/effect text to
  `CardCatalog` and the supported resource bundles.
- Register the effect in `TurnEngineFactory`.
- Add BVA and TDD tests for the Deck operation, effect, factory registration,
  card-catalog wiring and normal gameplay integration.
- Add the confirmed number of copies during game setup.

## Needs team confirmation

1. **Copies per game.** Proposal: four copies, added during setup with the other
   original cards.
2. **Empty and one-card piles.** Proposal: the card remains playable and is
   discarded even when reversing cannot change the pile.
3. **Nope.** Confirm that Nope cancels both the reversal and the private preview.
4. **Same-screen privacy.** The reordered cards use the existing private preview
   flow used by See the Future. Confirm that the preview is cleared during
   player handoff.
5. **Shared deck recipe.** Confirm when all three original card types are added
   during setup so the setup-size expectations are updated once.