# Exploding Kittens Game Rules

### Official Reference

This project follows the **Exploding Kittens: Original Edition** rules for 2–5 players.

- [Official rules page](https://www.explodingkittens.com/pages/rules-kittens)
- [Official English rulebook — 2022 edition](https://dumekj556jp75.cloudfront.net/exploding-kittens/English.pdf)

The linked rulebook defines the complete gameplay, card effects, and special combinations. The sections below specify the deck composition and setup requirements.

### Deck Composition

| Card                 | CardType                  |  Count |
|----------------------|---------------------------|-------:|
| Exploding Kitten     | EXPLODING_KITTEN          |      4 |
| Defuse               | DEFUSE                    |      6 |
| Attack               | ATTACK                    |      4 |
| Skip                 | SKIP                      |      4 |
| Favor                | FAVOR                     |      4 |
| Shuffle              | SHUFFLE                   |      4 |
| See the Future       | SEE_THE_FUTURE            |      5 |
| Nope                 | NOPE                      |      5 |
| Tacocat              | TACOCAT                   |      4 |
| Cattermelon          | CATTERMELON               |      4 |
| Hairy Potato Cat     | HAIRY_POTATO_CAT          |      4 |
| Beard Cat            | BEARD_CAT                 |      4 |
| Rainbow-Ralphing Cat | RAINBOW_RALPHING_CAT      |      4 |
| Total                |                           |     56 |

Original cards invented by the team are not part of this 56-card deck. They
are added during setup (step 5). Each game uses **4 Sniff Test**, **4 Cat Tax**
and **4 Time Reversal** cards. Their designs are described in
`docs/design/original-card-sniff-test.md`,
`docs/design/original-card-cat-tax.md`, and
`docs/design/original-card-time-reversal.md`.

### Game Setup

1. Remove all Exploding Kittens and Defuse cards.
2. Give each player one Defuse.
3. Return the extra Defuse cards:
    - **2–3 players:** return two; exclude the others.
    - **4–5 players:** return all remaining Defuses.
4. Shuffle and deal seven additional cards to each player.
5. Add one fewer Exploding Kitten than the number of players, and add 4 Sniff Test, 4 Cat Tax and 4 Time Reversal cards. Exclude unused Exploding Kittens.
6. Shuffle again to prepare the draw pile.
7. Choose the first player. Play proceeds clockwise.

Each player starts with eight cards, including **at least one Defuse**, **no Exploding Kittens** and **no original cards**. Additional Defuses may appear among the seven dealt cards.

## Derived Setup Counts

These counts follow from the composition and setup procedure above.

| Players | Defuses returned before dealing | Cards before dealing seven per player | Exploding Kittens added afterward | Sniff Tests added afterward | Cat Tax cards added afterward | Time Reversal cards added afterward | Final draw pile |
|---------|---------------------------------|---------------------------------------|-----------------------------------|-----------------------------|-------------------------------|-------------------------------------|-----------------|
| 2       | 2                               | 48                                    | 1                                 | 4                           | 4                             | 4                                   | 47              |
| 3       | 2                               | 48                                    | 2                                 | 4                           | 4                             | 4                                   | 41              |
| 4       | 2                               | 48                                    | 3                                 | 4                           | 4                             | 4                                   | 35              |
| 5       | 1                               | 47                                    | 4                                 | 4                           | 4                             | 4                                   | 28              |

### Additional Win Condition: Defuse Master

Invented by the team, in addition to the Original Edition rule that the last
surviving player wins.

- Each successful Defuse counts for the player who resolved the Exploding Kitten.
- The first player to complete **four** successful Defuses wins immediately; the
  game ends before the turn passes to the next player.
- Defuses are counted per player for the whole game, across Attack turns.
- The last-surviving-player rule still applies; whichever condition is met first
  ends the game.
- The engine reports which rule ended the game (`GameSnapshot.getWinReason()`), and
  the victory screen shows "Defuse master" instead of "Last cat standing".
