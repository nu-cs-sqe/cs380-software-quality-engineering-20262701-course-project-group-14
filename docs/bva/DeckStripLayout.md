# DeckStripLayout BVA

`DeckStripLayout` is the geometry of the Kitten placement screen: the draw pile is
laid out as a row of face-down cards with one open gap where the Kitten goes.
Slot `0` is the top of the draw pile and slot `cards` is the bottom. The screen
asks it where each card sits, where each gap's centre is, and which gap is closest
to the pointer while the Kitten is dragged. It has no JavaFX dependency.

All cases use a 680-pixel-wide row, 40-pixel cards, a 56-pixel gap and at most
30 pixels between neighbouring cards.

## Methods under test

| Method | Purpose |
|---|---|
| `DeckStripLayout(int cards, double width, double cardWidth, double gapWidth, double maxStep)` | Rejects a negative card count; spreads the cards so that the row, including the gap, fits the width and is centred. |
| `holeCenter(int slot)` | Horizontal centre of the gap when it is open at `slot`. |
| `nearestSlot(double x)` | The slot whose gap centre is closest to `x`; ties go to the slot nearer the top. |
| `cardX(int card, int slot)` | Left edge of card `card` while the gap is open at `slot`; cards at or after the gap move right by the gap width. |

## Test cases

| ID | State of the system | Input | Expected output | Implemented? |
|---|---|---|---|---|
| DSL-01 | Layout with `-1` cards. | Construct. | Throws `IllegalArgumentException`. | :white_check_mark: |
| DSL-02 | Empty draw pile (`0` cards). | `holeCenter(0)`, `nearestSlot(0)`, `nearestSlot(680)`. | `340.0`; the only slot `0` both times. | :white_check_mark: |
| DSL-03 | `3` cards (spacing capped at 30, row centred at x = 262). | `nearestSlot(-1000)`, `nearestSlot(5000)`. | `0` (top) and `3` (bottom). | :white_check_mark: |
| DSL-04 | `3` cards; gap centres 325 (slot 1) and 355 (slot 2). | `nearestSlot(340)` (exactly between), `nearestSlot(341)`. | `1` (the tie goes to the top), then `2`. | :white_check_mark: |
| DSL-05 | `3` cards; gap open at slot `1`. | `cardX(0, 1)`, `cardX(1, 1)`, `cardX(2, 1)`. | `262`, `348`, `378`: the card above the gap stays, the two below move right by 56. | :white_check_mark: |
| DSL-06 | `1` card (no spacing needed). | `holeCenter(0)`, `holeCenter(1)`. | `320` (above the card) and `360` (below it). | :white_check_mark: |
| DSL-07 | `40` cards (spacing shrinks to fit). | `cardX(0, 40)`, `holeCenter(40)`. | `0` and `652`: the row fills exactly the 680-pixel width. | :white_check_mark: |

`DefusePositionDialog` uses this layout: the cards ease toward `cardX` for the
current slot, a glowing gap follows `holeCenter`, and dragging the Kitten selects
`nearestSlot` under the pointer; releasing it slips the Kitten in. The arrow keys,
Home/End and the Top, Bottom and Random buttons choose a slot too.
`DefusePositionDialogJavaFxSmokeTests` checks the arrow keys and Enter, both ends
of the range, the Bottom button with Confirm, and that Esc returns no position.
