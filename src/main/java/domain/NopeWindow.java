package domain;

import java.util.List;

/** Holds a played action while the players who hold a Nope answer in seat order. */
final class NopeWindow implements PendingAction {
    private final List<Integer> responders;

    NopeWindow(List<Integer> responders) {
        this.responders = List.copyOf(responders);
    }

    int getResponder() {
        return responders.get(0);
    }

    @Override
    public TurnPhase getPhase() {
        return TurnPhase.AWAITING_NOPE;
    }
}
