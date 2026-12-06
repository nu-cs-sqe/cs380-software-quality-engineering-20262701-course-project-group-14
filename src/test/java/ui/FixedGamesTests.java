package ui;

import domain.Card;
import domain.CardType;
import domain.GameState;
import domain.Player;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FixedGamesTests {

    @Test
    public void Names_ListsTheFixedGamesWithDefuseFirst() {
        assertEquals(List.of("defuse", "sniff", "cards", "defuse-master"), FixedGames.names());
        assertEquals("defuse", FixedGames.DEFAULT_NAME);
    }

    @Test
    public void Create_Defuse_GivesAdaTheOnlyDefuseWithAKittenOnTop() {
        GameState state = FixedGames.create("defuse");

        assertEquals(List.of(CardType.DEFUSE, CardType.SKIP, CardType.ATTACK),
                typesOf(state.getPlayers().get(0)));
        assertEquals(List.of(CardType.SKIP, CardType.TACOCAT), typesOf(state.getPlayers().get(1)));
        assertEquals(List.of(CardType.EXPLODING_KITTEN, CardType.CATTERMELON, CardType.BEARD_CAT),
                deckOf(state));
        assertEquals("Ada", state.getCurrentPlayer().getName());
    }

    @Test
    public void Create_Sniff_GivesAdaSniffTestWithAKittenOnTop() {
        GameState state = FixedGames.create("sniff");

        assertEquals(List.of(CardType.SNIFF_TEST, CardType.SKIP), typesOf(state.getPlayers().get(0)));
        assertEquals(List.of(CardType.SKIP), typesOf(state.getPlayers().get(1)));
        assertEquals(List.of(CardType.EXPLODING_KITTEN, CardType.TACOCAT, CardType.CATTERMELON),
                deckOf(state));
        assertEquals("Ada", state.getCurrentPlayer().getName());
    }

    @Test
    public void Create_Cards_GivesAdaOnePlayableCardOfEachKindWithAnEliminatedSeat() {
        GameState state = FixedGames.create("cards");

        assertEquals(List.of(CardType.ATTACK, CardType.SKIP, CardType.FAVOR, CardType.SNIFF_TEST,
                CardType.TACOCAT, CardType.TACOCAT, CardType.DEFUSE), typesOf(state.getPlayers().get(0)));
        assertEquals(List.of(CardType.CATTERMELON, CardType.BEARD_CAT, CardType.SKIP),
                typesOf(state.getPlayers().get(1)));
        assertTrue(state.getPlayers().get(2).isEliminated());
        assertEquals(List.of(CardType.TACOCAT, CardType.EXPLODING_KITTEN, CardType.SKIP, CardType.ATTACK,
                CardType.CATTERMELON, CardType.HAIRY_POTATO_CAT), deckOf(state));
        assertEquals("Ada", state.getCurrentPlayer().getName());
    }

    @Test
    public void Create_DefuseMaster_GivesAdaFourDefusesWithAKittenOnTop() {
        GameState state = FixedGames.create("defuse-master");

        assertEquals(List.of(CardType.DEFUSE, CardType.DEFUSE, CardType.DEFUSE, CardType.DEFUSE,
                CardType.SKIP), typesOf(state.getPlayers().get(0)));
        assertEquals(List.of(CardType.SKIP), typesOf(state.getPlayers().get(1)));
        assertEquals(List.of(CardType.EXPLODING_KITTEN, CardType.TACOCAT, CardType.CATTERMELON,
                CardType.BEARD_CAT, CardType.HAIRY_POTATO_CAT), deckOf(state));
    }

    @Test
    public void Create_UnknownName_ThrowsWithTheNamesToChooseFrom() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> FixedGames.create("nope"));

        assertEquals("Unknown fixed game \"nope\". Choose one of: defuse, sniff, cards, defuse-master.",
                exception.getMessage());
    }

    @Test
    public void Create_CalledTwice_ReturnsTheSameStartInNewObjects() {
        GameState first = FixedGames.create("defuse");
        first.getDeck().drawCard();

        GameState second = FixedGames.create("defuse");

        assertEquals(3, second.getDeck().size());
        assertEquals(CardType.EXPLODING_KITTEN, second.getDeck().peekTop(1).get(0).getType());
    }

    private static List<CardType> typesOf(Player player) {
        List<CardType> types = new ArrayList<>();
        for (Card card : player.getHand()) {
            types.add(card.getType());
        }
        return types;
    }

    private static List<CardType> deckOf(GameState state) {
        List<CardType> types = new ArrayList<>();
        for (Card card : state.getDeck().peekTop(state.getDeck().size())) {
            types.add(card.getType());
        }
        return types;
    }
}
