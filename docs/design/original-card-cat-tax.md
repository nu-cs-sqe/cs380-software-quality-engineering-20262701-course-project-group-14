# Original Card Proposal: Cat Tax

> Status: Proposed by Qingyang Xu. Confirmed by the team: 4 copies per game.

## Card

| Field | Value |
|---|---|
| Name | Cat Tax |
| `CardType` | `CAT_TAX` |
| Kind | Single action card; no target or second card to choose |
| Ends the turn | No |

**Effect.** The other active player with the most cards gives the current player
one random card. That player must have more cards than the current player has
after playing Cat Tax. The current player's turn continues.

## Why this card

- It helps players with fewer cards catch up.
- The current player cannot choose who pays or which card is taken. This makes
  it different from Favor and Cat Card pairs.

## Play conditions

- It can be played only in `ACTIONS_ALLOWED`.
- At least one other active player must have more cards than the current player
  will have after playing Cat Tax. Otherwise, the play is rejected with
  `PRECONDITION_NOT_MET`, and nothing changes.
- Eliminated players are ignored.

## Player choices

None. If players are tied for the most cards, the first tied player after the
current player in turn order pays.

## State changes

- Cat Tax goes to the discard pile.
- One random card moves from the paying player to the current player. It can be
  any card, including Defuse.
- The draw pile, other players' hands, current player, and number of turns left
  do not change.

## Nope

Cat Tax can be Noped. It stays in the discard pile, but no card moves. If it is
not canceled, hand sizes are compared again after all Nope responses. If no
other active player has more cards by then, no card moves and the turn continues.

## Examples

- **Success:** Player 1 has `[CAT_TAX, SKIP]`, Player 2 has
  `[ATTACK, DEFUSE, NOPE]`, and Player 3 has `[FAVOR, SHUFFLE]`. Player 1 plays
  Cat Tax and has one card left. Player 2 has the most cards. The random source
  selects index `1`, so Player 1 takes `DEFUSE`. Player 1 now has
  `[SKIP, DEFUSE]`, Player 2 has `[ATTACK, NOPE]`, and Player 1's turn continues.
- **Tie:** The turn order is Player 1, 2, 3, 4. After playing Cat Tax, Player 1
  has one card, Player 2 has two, and Players 3 and 4 each have four. Player 3
  comes before Player 4 in turn order, so only Player 3 gives Player 1 one
  random card.
- **Boundary:** Player 1 has `[CAT_TAX, SKIP]`, and Players 2 and 3 each have one
  card. After playing Cat Tax, Player 1 would also have one card. No one would
  have more cards, so the play is rejected and nothing changes. If Player 2 had
  two cards, Cat Tax could be played.

## Implementation notes

- `CatTaxEffect` implements `CardEffect`. Its constructor receives the players
  in turn order and a `RandomSource`, so the interface does not change.
- `canPlay` runs before Cat Tax leaves the hand, and `play` runs after it leaves.
- Registration in `TurnEngineFactory` (`TEF-13`, `TEF-14`), the card face, and
  the messages `cattax.collected` and `cattax.no-payer` (`GPC-CT-01` to
  `GPC-CT-04`) are done. Nope support will follow the Nope window.
- Add `CAT_TAX` to `Deck.ORIGINAL_CARDS` so the standard deck stays at 56 cards.
- Use a fixed `RandomSource` in tests.

## Needs team confirmation

1. **Copies per game.** Confirmed: 4 copies, added to the draw pile during setup
   together with the 4 Sniff Tests (`GSC-34`, `GSC-35`).
2. **Ties.** Confirm that the first tied player in turn order pays.
3. **Nope.** Confirm the rules above when the Nope window is designed.
