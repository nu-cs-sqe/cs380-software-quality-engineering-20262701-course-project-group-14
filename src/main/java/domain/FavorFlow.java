package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

final class FavorFlow implements PendingAction {
    private final Player requester;
    private final Player target;
    private final int targetIndex;
    private boolean resolved;

    FavorFlow(Player requester, Player target, int targetIndex) {
        this.requester = Objects.requireNonNull(requester, "Requester must not be null.");
        this.target = Objects.requireNonNull(target, "Target must not be null.");
        validateTarget(targetIndex);
        this.targetIndex = targetIndex;
    }

    private void validateTarget(int index) {
        if (index < 0) {
            throw new IllegalArgumentException("Target index must not be negative.");
        }
        if (target == requester) {
            throw new IllegalArgumentException("Target must be another player.");
        }
        if (target.isEliminated()) {
            throw new IllegalArgumentException("Target must still be in the game.");
        }
        if (target.getHand().isEmpty()) {
            throw new IllegalArgumentException("Target must have a card to give.");
        }
    }

    @Override
    public TurnPhase getPhase() {
        return TurnPhase.AWAITING_FAVOR_GIFT;
    }

    int getTargetIndex() {
        return targetIndex;
    }

    List<CardType> getChoices(int respondingIndex) {
        if (respondingIndex != targetIndex) {
            return List.of();
        }
        List<CardType> choices = new ArrayList<>();
        for (Card card : target.getHand()) {
            choices.add(card.getType());
        }
        return List.copyOf(choices);
    }

    PlayResult submitGift(int respondingIndex, int handIndex) {
        if (resolved) {
            return PlayResult.rejected(PlayFailure.NO_PENDING_ACTION);
        }
        if (respondingIndex != targetIndex) {
            return PlayResult.rejected(PlayFailure.INVALID_RESPONDER);
        }
        if (handIndex < 0 || handIndex >= target.getHand().size()) {
            return PlayResult.rejected(PlayFailure.INVALID_HAND_INDEX);
        }
        requester.addCard(target.removeCardAt(handIndex));
        resolved = true;
        return PlayResult.continueTurn(List.of());
    }
}
