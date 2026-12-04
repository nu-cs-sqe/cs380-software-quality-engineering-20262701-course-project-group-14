package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TurnEngineFavorTests {

    private static Player playerWith(String name, CardType... types) {
        Player player = new Player(name);
        for (CardType type : types) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static List<CardType> typesOf(Player player) {
        List<CardType> types = new ArrayList<>();
        for (Card card : player.getHand()) {
            types.add(card.getType());
        }
        return types;
    }

    private static Deck deckOf(CardType... types) {
        List<Card> cards = new ArrayList<>();
        for (CardType type : types) {
            cards.add(new Card(type));
        }
        return Deck.fromTopToBottom(cards);
    }

    private static TurnEngine engineFor(DiscardPile discardPile, Deck deck, Player... players) {
        return new TurnEngine(
                new GameState(List.of(players), deck),
                discardPile,
                new ExplodingKittenResolver(discardPile),
                Map.of(CardType.ATTACK, new AttackEffect(), CardType.SKIP, new SkipEffect())
        );
    }

    private static void assertRejected(PlayFailure failure, PlayResult result) {
        assertEquals(PlayStatus.REJECTED, result.getStatus());
        assertEquals(failure, result.getFailure());
    }

    // A holds [FAVOR, SKIP] and is current; B holds [ATTACK, TACOCAT]; the deck is [SHUFFLE, NOPE].
    private static final class FavorGame {
        private final Player a = playerWith("A", CardType.FAVOR, CardType.SKIP);
        private final Player b = playerWith("B", CardType.ATTACK, CardType.TACOCAT);
        private final Deck deck = deckOf(CardType.SHUFFLE, CardType.NOPE);
        private final DiscardPile discardPile = new DiscardPile();
        private final TurnEngine engine = engineFor(discardPile, deck, a, b);

        private FavorGame started() {
            engine.playCard(PlayCommand.targeted(0, 1));
            return this;
        }

        private void assertUnchanged() {
            assertEquals(List.of(CardType.FAVOR, CardType.SKIP), typesOf(a));
            assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), typesOf(b));
            assertEquals(2, deck.size());
            assertEquals(0, discardPile.size());
            assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
            assertEquals(0, engine.getSnapshot().getCurrentPlayerIndex());
        }

        private void assertWaitingForGift() {
            assertEquals(TurnPhase.AWAITING_FAVOR_GIFT, engine.getPhase());
            assertEquals(List.of(CardType.SKIP), typesOf(a));
            assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), typesOf(b));
            assertEquals(2, deck.size());
            assertEquals(1, discardPile.size());
            assertEquals(OptionalInt.of(1), engine.getSnapshot().getPendingFavorTargetIndex());
            assertEquals(0, engine.getSnapshot().getCurrentPlayerIndex());
        }
    }

    // TE-FV-01
    @Test
    public void PlayFavor_ValidTarget_WaitsForTheGift() {
        FavorGame game = new FavorGame();

        PlayResult result = game.engine.playCard(PlayCommand.targeted(0, 1));

        assertEquals(PlayStatus.AWAITING_FAVOR_GIFT, result.getStatus());
        assertEquals(PlayFailure.NONE, result.getFailure());
        game.assertWaitingForGift();
        assertEquals(CardType.FAVOR, game.discardPile.top().orElseThrow().getType());
        assertEquals(1, game.engine.getSnapshot().getRemainingTurns());
    }

    // TE-FV-02
    @Test
    public void PlayFavor_WithoutTarget_RejectsWithoutChange() {
        FavorGame game = new FavorGame();

        PlayResult result = game.engine.playCard(0);

        assertRejected(PlayFailure.INVALID_SELECTION, result);
        game.assertUnchanged();
    }

    // TE-FV-03
    @Test
    public void PlayFavor_TargetingSelf_RejectsWithoutChange() {
        FavorGame game = new FavorGame();

        PlayResult result = game.engine.playCard(PlayCommand.targeted(0, 0));

        assertRejected(PlayFailure.INVALID_TARGET, result);
        game.assertUnchanged();
    }

    // TE-FV-04
    @Test
    public void PlayFavor_TargetSeatPastLastPlayer_RejectsWithoutChange() {
        FavorGame game = new FavorGame();

        PlayResult result = game.engine.playCard(PlayCommand.targeted(0, 2));

        assertRejected(PlayFailure.INVALID_TARGET, result);
        game.assertUnchanged();
    }

    // TE-FV-05
    @Test
    public void PlayFavor_EliminatedTarget_RejectsWithoutChange() {
        Player a = playerWith("A", CardType.FAVOR);
        Player b = playerWith("B", CardType.ATTACK);
        Player c = playerWith("C", CardType.SKIP);
        b.eliminate();
        DiscardPile discardPile = new DiscardPile();
        TurnEngine engine = engineFor(discardPile, deckOf(CardType.SHUFFLE), a, b, c);

        PlayResult result = engine.playCard(PlayCommand.targeted(0, 1));

        assertRejected(PlayFailure.INVALID_TARGET, result);
        assertEquals(List.of(CardType.FAVOR), typesOf(a));
        assertEquals(List.of(CardType.ATTACK), typesOf(b));
        assertEquals(0, discardPile.size());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // TE-FV-06
    @Test
    public void PlayFavor_TargetWithoutCards_RejectsWithoutChange() {
        Player a = playerWith("A", CardType.FAVOR);
        Player b = playerWith("B");
        DiscardPile discardPile = new DiscardPile();
        TurnEngine engine = engineFor(discardPile, deckOf(CardType.SHUFFLE), a, b);

        PlayResult result = engine.playCard(PlayCommand.targeted(0, 1));

        assertRejected(PlayFailure.TARGET_HAND_EMPTY, result);
        assertEquals(List.of(CardType.FAVOR), typesOf(a));
        assertEquals(0, discardPile.size());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // TE-FV-07
    @Test
    public void PlayCard_SkipWithTarget_RejectsWithoutChange() {
        FavorGame game = new FavorGame();

        PlayResult result = game.engine.playCard(PlayCommand.targeted(1, 1));

        assertRejected(PlayFailure.INVALID_SELECTION, result);
        game.assertUnchanged();
    }

    // TE-FV-08
    @Test
    public void Draw_WhileFavorPending_RejectsPendingAction() {
        FavorGame game = new FavorGame().started();

        DrawResult result = game.engine.draw();

        assertEquals(DrawStatus.REJECTED_PENDING_ACTION, result.getStatus());
        game.assertWaitingForGift();
    }

    // TE-FV-09
    @Test
    public void PlayCard_WhileFavorPending_RejectsActionPending() {
        FavorGame game = new FavorGame().started();

        PlayResult result = game.engine.playCard(0);

        assertRejected(PlayFailure.ACTION_PENDING, result);
        game.assertWaitingForGift();
    }

    // TE-FV-10
    @Test
    public void PlayCard_NegativeIndexWhileFavorPending_RejectsActionPending() {
        FavorGame game = new FavorGame().started();

        PlayResult result = game.engine.playCard(-1);

        assertRejected(PlayFailure.ACTION_PENDING, result);
        game.assertWaitingForGift();
    }

    // TE-FV-11
    @Test
    public void ResolveDefuse_WhileFavorPending_ReportsNotAwaitingDefuse() {
        FavorGame game = new FavorGame().started();

        DefuseResult result = game.engine.resolveDefuse(0);

        assertEquals(DefuseResult.NOT_AWAITING_DEFUSE, result);
        game.assertWaitingForGift();
    }

    // TE-FV-12
    @Test
    public void GetFavorChoices_ByTarget_ReturnsTargetHand() {
        FavorGame game = new FavorGame().started();

        List<CardType> choices = game.engine.getFavorChoices(1);

        assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), choices);
        game.assertWaitingForGift();
    }

    // TE-FV-13
    @Test
    public void GetFavorChoices_ByRequester_ReturnsEmptyList() {
        FavorGame game = new FavorGame().started();

        List<CardType> choices = game.engine.getFavorChoices(0);

        assertTrue(choices.isEmpty());
    }

    // TE-FV-14
    @Test
    public void GetFavorChoices_WithoutPendingFavor_ReturnsEmptyList() {
        FavorGame game = new FavorGame();

        List<CardType> choices = game.engine.getFavorChoices(1);

        assertTrue(choices.isEmpty());
        game.assertUnchanged();
    }

    // TE-FV-15
    @Test
    public void SubmitFavorGift_ByTarget_GivesCardAndContinuesTurn() {
        FavorGame game = new FavorGame().started();

        PlayResult result = game.engine.submitFavorGift(1, 1);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(CardType.SKIP, CardType.TACOCAT), typesOf(game.a));
        assertEquals(List.of(CardType.ATTACK), typesOf(game.b));
        assertEquals(TurnPhase.ACTIONS_ALLOWED, game.engine.getPhase());
        GameSnapshot snapshot = game.engine.getSnapshot();
        assertEquals(OptionalInt.empty(), snapshot.getPendingFavorTargetIndex());
        assertEquals(0, snapshot.getCurrentPlayerIndex());
        assertEquals(1, snapshot.getRemainingTurns());
        assertEquals(DrawStatus.NORMAL_CARD_DRAWN, game.engine.draw().getStatus());
        assertEquals(1, game.engine.getSnapshot().getCurrentPlayerIndex());
    }

    // TE-FV-16
    @Test
    public void SubmitFavorGift_ByRequester_RejectsAndKeepsWaiting() {
        FavorGame game = new FavorGame().started();

        PlayResult result = game.engine.submitFavorGift(0, 0);

        assertRejected(PlayFailure.INVALID_RESPONDER, result);
        game.assertWaitingForGift();
    }

    // TE-FV-17
    @Test
    public void SubmitFavorGift_IndexEqualToHandSize_RejectsAndKeepsWaiting() {
        FavorGame game = new FavorGame().started();

        PlayResult result = game.engine.submitFavorGift(1, 2);

        assertRejected(PlayFailure.INVALID_HAND_INDEX, result);
        game.assertWaitingForGift();
    }

    // TE-FV-18
    @Test
    public void SubmitFavorGift_WithoutPendingFavor_RejectsWithoutChange() {
        FavorGame game = new FavorGame();

        PlayResult result = game.engine.submitFavorGift(1, 0);

        assertRejected(PlayFailure.NO_PENDING_ACTION, result);
        game.assertUnchanged();
    }

    // TE-FV-19
    @Test
    public void SubmitFavorGift_WhileDefusePending_RejectsAndKeepsDefuse() {
        Player a = playerWith("A", CardType.DEFUSE, CardType.FAVOR);
        Player b = playerWith("B", CardType.ATTACK);
        TurnEngine engine = engineFor(new DiscardPile(),
                deckOf(CardType.EXPLODING_KITTEN, CardType.SHUFFLE), a, b);
        engine.draw();

        PlayResult result = engine.submitFavorGift(1, 0);

        assertRejected(PlayFailure.NO_PENDING_ACTION, result);
        assertEquals(TurnPhase.AWAITING_DEFUSE_POSITION, engine.getPhase());
        assertEquals(List.of(CardType.DEFUSE, CardType.FAVOR), typesOf(a));
        assertEquals(List.of(CardType.ATTACK), typesOf(b));
    }

    // TE-FV-20
    @Test
    public void SubmitFavorGift_AfterGameOver_RejectsGameOver() {
        Player a = playerWith("A", CardType.FAVOR);
        Player b = playerWith("B", CardType.ATTACK);
        TurnEngine engine = engineFor(new DiscardPile(), deckOf(CardType.EXPLODING_KITTEN), a, b);
        engine.draw();

        PlayResult result = engine.submitFavorGift(1, 0);

        assertRejected(PlayFailure.GAME_OVER, result);
        assertEquals(TurnPhase.GAME_OVER, engine.getPhase());
        assertEquals(List.of(CardType.ATTACK), typesOf(b));
    }

    // TE-FV-21
    @Test
    public void SubmitFavorGift_DuringAttackTurns_KeepsRemainingTurns() {
        Player a = playerWith("A", CardType.ATTACK);
        Player b = playerWith("B", CardType.FAVOR);
        Player c = playerWith("C", CardType.TACOCAT);
        TurnEngine engine = engineFor(new DiscardPile(), deckOf(CardType.SHUFFLE), a, b, c);
        engine.playCard(0);

        engine.playCard(PlayCommand.targeted(0, 2));

        assertEquals(2, engine.getSnapshot().getRemainingTurns());
        assertEquals(1, engine.getSnapshot().getCurrentPlayerIndex());

        PlayResult result = engine.submitFavorGift(2, 0);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(CardType.TACOCAT), typesOf(b));
        assertTrue(c.getHand().isEmpty());
        assertEquals(2, engine.getSnapshot().getRemainingTurns());
        assertEquals(1, engine.getSnapshot().getCurrentPlayerIndex());
    }
}
