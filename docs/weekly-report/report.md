# Week 3 (10/12/2026-10/18/2026)
**Planning and Progress Tracking**:
1. [done] Sifan Liu, Qingyang Xu, Xiaoyi Wang: Introduced ourselves, set up the repository and scheduled a weekly team meeting for Wednesdays at 1:00 PM.
2. [not started] All team members: Develop a detailed project plan and assign initial tasks during next week's meeting.

# Week 4 (10/19/2026-10/25/2026)
**Planning and Progress Tracking**:
1. [done] All team members: Finalized Game Setup plan and assigned tasks
2. [done] Xiaoyi Wang: Configured Gradle and JavaFX; implemented the JavaFX game setup UI, GameSetupController, BVA/TDD tests, and domain integration (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/10)
3. [done] Sifan Liu: Card and Deck classes, confirm deck rules from reference project (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/11)
4. [done] Qingyang Xu: Player, StartingHandDealer and GameState classes with BVA/TDD tests (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/12); game setup integration test (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/15); GitHub Project setup
5. [to be discussed] Qingyang Xu, Xiaoyi Wang: No test fails if the final shuffle after adding Exploding Kittens (AC 5) is removed, because current tests only check card counts. Need a test that verifies shuffle() is called after the Exploding Kittens are added (tracked on the project board)

# Week 5 (10/26/2026-11/01/2026)
**Planning and Progress Tracking**:
1. [not started; carried over to Week 6] All team members: Implement one complete turn. The team had exams this week.

# Week 6 (11/02/2026-11/08/2026)
**Planning and Progress Tracking**:
1. [done] All team members: Addressed the instructor code review (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/18, https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/19), merged the setup integration test (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/15), and planned Week 6 on the Project Board (#20)
2. [TODO] Sifan Liu: Static analysis, deterministic Deck, and See the Future (#21)
3. [TODO] Xiaoyi Wang: Turn contracts, TurnEngine, and Skip (#22) (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/24)
4. [60% done] Qingyang Xu: DiscardPile, Player elimination, and GameState turn order are done; ExplodingKittenResolver and DefuseDialog are carried over to Week 7 (#23) (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/25)

# Week 7 (11/09/2026-11/15/2026)

**Planning and Progress Tracking**:
1. [80% done] Xiaoyi Wang: Implemented and tested TurnEngine and Skip, and connected Game Setup to the gameplay screen. Full-turn integration is pending. (PRs #28–#30)
2. [in progress] Sifan Liu: Addressed the Week 7 instructor feedback on Deck removal validation and worked on indexed card insertion for Defuse and fixed-order deck construction, with BVA/TDD tests. The changes were later submitted in #44.

# Week 8 (11/16/2026-11/22/2026)

**Planning and Progress Tracking**:
1. [in review] Xiaoyi Wang: Submitted gameplay wiring and normal-turn integration tests (#33, #34, #35), the JaCoCo/PIT baseline (#42), and the i18n plan (#39). Final integration with the real Deck and Resolver carries over to Week 9. Tracked in #36.
2. [in review] Sifan Liu: Submitted indexed Deck insertion for Defuse, fixed-order deck construction, and the instructor-requested removal validation refactoring with BVA/TDD tests (#44). Began Deck peeking for See the Future. Fixed games and the remaining quality-tool work were still in progress (#38).
3. [not started] Qingyang Xu: Complete Kitten/Defuse resolution, elimination integration, instructor-requested dealer refactoring, and the integration testing plan (#37).

# Week 9 (11/23/2026-11/29/2026)

**Planning and Progress Tracking**:
1. [done] Qingyang Xu: Merged DiscardPile, player elimination, and turn order (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/25).
2. [in review] Qingyang Xu: Implemented ExplodingKittenResolver with BVA/TDD tests (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/59), refactored StartingHandDealer (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/61), added the proposal, core effect, and BVA/TDD tests for the original card Cat Tax (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/63), and drafted the Integration Testing Plan (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/issues/62).
3. [not started] Qingyang Xu: Favor and integration tests. Favor is planned after the pending-action slot (W9-B) merges. The integration tests need the turn engine, real resolver, and Favor to be connected.
4. [done] Xiaoyi Wang: Merged the Week 9 card action contracts (#45), the original card Sniff Test with its proposal and BVA/TDD tests (#49), and Checkstyle and SpotBugs in the build with the team coding standard (#41).
5. [in review] Xiaoyi Wang: Finished the turn-engine stack: Attack registration (#46, merged into the stack), gameplay entry on the real turn engine (#33, #35), Cat Card pairs (#47), the pending-action slot W9-B (#48), Sniff Test in the turn engine (#50), gameplay table polish (#51), English and Simplified Chinese with a language menu (#52), the new win condition Defuse Master (#53), a Checkstyle/SpotBugs cleanup of the stack (#55), player names and cat faces at setup (#56), end-of-game scenario tests (#57) and the README (#58). Also covered the remaining PIT survivors and documented the test exceptions (#54). The stack reaches `main` after the real ExplodingKittenResolver (#59) is merged.
6. [to be discussed] Xiaoyi Wang: Add Sniff Test to the game during setup. Proposal: 4 copies added after the starting hands are dealt, so the draw pile grows by 4 (docs/design/original-card-sniff-test.md).
7. [in review] Sifan Liu: Merged the Deck work submitted at the end of Week 8 (#44), including indexed insertion for Defuse, fixed-order deck construction, input validation, and BVA/TDD tests for Deck28–Deck38. Continued the planned Deck peeking work needed by See the Future (#38).

# Week 10 (11/30/2026-12/06/2026)

**Planning and Progress Tracking**:
1. [done] Qingyang Xu: Added the Kitten and Defuse integration tests W9-IT02 and W9-IT03 (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/71), implemented Favor with BVA/TDD tests (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/72) and its integration test W9-IT07 (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/73), wired Cat Tax into the game and added 4 copies to the draw pile at setup (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/81), and reviewed and merged #54, #56, #58, #66, #67, #70, #75, #76 and #77.
2. [done] Qingyang Xu: Updated the Week 8 PIT findings: the StartingHandDealer boundary mutant is resolved, and the two setup shuffle mutants are a documented limitation following the Week 6 instructor feedback (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/85).
3. [done] Xiaoyi Wang: The Week 9 turn-engine stack reached `main` through the normal-turn integration test (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/33). Merged the remaining boundary tests and test exceptions (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/54), player names and cat faces at setup (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/56), the README (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/58), the handoff screen between turns (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/66), placing the Kitten by dragging it into the draw pile (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/67), four Sniff Test cards in the draw pile at setup (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/75), the turn-order integration tests W9-IT01 and W9-IT09 (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/76), and the removal of the temporary `Deck.peekTopCard` (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/77). Reviewed #68, #69, #71, #72, #73, #81 and #82.
4. [done] Xiaoyi Wang: Added `FixedGameStateBuilder` and `./gradlew runFixed` for fixed demo games, carried over from Week 8 (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/83), the Three of a kind special combo from the official rules, with the matching cards picked by hand (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/84), and the Nope card: one question per round lists the players who hold a Nope, a Nope can answer a Nope, and an odd number of Nopes cancels the action card or combo (https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-14/pull/88). Reviewed #85, #86 and #89.
5. [done] Sifan Liu: Implemented and merged immutable Deck peeking for See the Future (#68), including boundary tests for negative, zero, exact-size, oversized, and empty-deck requests, and checks that the returned snapshot is unmodifiable and does not change after later draws. Implemented and merged the See the Future effect (#69) and Shuffle effect (#70), with BVA/TDD tests for valid and null inputs, small and empty decks, preservation of game state, and deterministic shuffling.
6. [done] Sifan Liu: Implemented and submitted gameplay wiring for See the Future (#78) and Shuffle (#79), including TurnEngineFactory registration and tests. Designed and implemented the Time Reversal original card (#82): reversing up to the top three cards, revealing their new order, keeping the current turn active, adding four copies during setup, and providing an icon and English/Chinese card text. Added BVA/TDD tests for Deck reversal and the card effect, plus factory, setup, and gameplay integration tests. These PRs were submitted during Week 10 and merged into main on December 7, after addressing review feedback.

# One section per week until the last week of class (the week before the Finals week)


# Week X (XX/XX/2026-XX/XX/2026) TEMPLATE (You can change the format to whatever the team likes better)
**Planning and Progress Tracking**:
1. [done] Person: Task (Links to PR)
2. [not started] Person: Task (Links to PR)
3. [80% done] Person: Task (Links to PR)
