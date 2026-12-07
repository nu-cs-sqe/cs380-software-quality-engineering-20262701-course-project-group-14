# Fixed Games for Manual Checks

`./gradlew runFixed` opens the game window on a fixed game instead of the setup
screen, so a manual check starts from the same hands and draw pile every time.

```bash
./gradlew runFixed                         # the default game: defuse
./gradlew runFixed --args="sniff"          # another game
./gradlew runFixed --args="cards zh-CN"    # with Simplified Chinese
```

The task runs `ui.FixedGameLauncher` from the test class path. The games are in
`src/test/java/ui/FixedGames.java` and are built with
`domain.FixedGameStateBuilder`, which integration tests can also use (BVA:
`docs/bva/FixedGameStateBuilder.md` and `docs/bva/FixedGames.md`). An unknown
game or language stops the task with the list of valid names before a window
opens. The opt-in smoke test `FixedGameJavaFxSmokeTests` opens every game in
the real view.

Decks are listed from top to bottom. Ada is always the first player.

## `defuse` — Defuse dialog, elimination and game over

- Ada `[DEFUSE, SKIP, ATTACK]`, Bo `[SKIP, TACOCAT]`.
- Deck `[EXPLODING_KITTEN, CATTERMELON, BEARD_CAT]`.

Check:

1. Ada draws the Kitten and the Defuse dialog opens. Cancel it: Ada stays in
   the Defuse phase and cannot draw or play.
2. Reopen the dialog, put the Kitten on top and confirm. The handoff screen
   asks for Bo.
3. Bo has no Defuse, draws the Kitten and is eliminated. The winner screen
   names Ada; **Return to setup** opens a new setup screen.

## `sniff` — the original card Sniff Test

- Ada `[SNIFF_TEST, SKIP]`, Bo `[SKIP]`.
- Deck `[EXPLODING_KITTEN, TACOCAT, CATTERMELON]`.

Check: Ada plays Sniff Test, sees that the top card was a Kitten and that it
moved to the bottom. Ada's turn continues, and her draw is the safe `TACOCAT`.

## `cards` — one playable card of each kind

- Ada `[ATTACK, SKIP, FAVOR, SNIFF_TEST, TACOCAT, TACOCAT, DEFUSE]`,
  Bo `[CATTERMELON, BEARD_CAT, SKIP]`, Cy eliminated.
- Deck `[TACOCAT, EXPLODING_KITTEN, SKIP, ATTACK, CATTERMELON, HAIRY_POTATO_CAT]`.

Check: Sniff Test shows the safe `TACOCAT` on top; the `TACOCAT` pair and
Favor offer only Bo, never the eliminated Cy; Favor hands the computer to Bo to
pick a gift; Skip and Attack end the turn; Defuse cannot be played by hand.

## `defuse-master` — the Defuse Master win condition

- Ada `[DEFUSE, DEFUSE, DEFUSE, DEFUSE, SKIP]`, Bo `[SKIP]`.
- Deck `[EXPLODING_KITTEN, TACOCAT, CATTERMELON, BEARD_CAT, HAIRY_POTATO_CAT]`.

Check: four times, Ada draws the Kitten and puts it back one card below the
top; Bo then draws the card above it. The game continues after the first three
Defuses, and the fourth Defuse ends the game with Ada as the Defuse Master.
