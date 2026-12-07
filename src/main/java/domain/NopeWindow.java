package domain;

import java.util.List;
import java.util.function.Supplier;

/** Holds a played action while the players who hold a Nope answer in seat order. */
final class NopeWindow implements PendingAction {
    private final Supplier<PlayResult> action;
    private List<Integer> responders;
    private boolean cancelled;

    NopeWindow(Supplier<PlayResult> action, List<Integer> responders) {
        this.action = action;
        this.responders = List.copyOf(responders);
    }

    void addNope(List<Integer> nextRound) {
        cancelled = !cancelled;
        responders = List.copyOf(nextRound);
    }

    void pass() {
        responders = responders.subList(1, responders.size());
    }

    boolean isOpen() {
        return !responders.isEmpty();
    }

    PlayResult resolve() {
        return cancelled ? PlayResult.cancelledByNope() : action.get();
    }

    List<Integer> getRound() {
        return responders;
    }

    int getResponder() {
        return responders.get(0);
    }

    @Override
    public TurnPhase getPhase() {
        return TurnPhase.AWAITING_NOPE;
    }
}
