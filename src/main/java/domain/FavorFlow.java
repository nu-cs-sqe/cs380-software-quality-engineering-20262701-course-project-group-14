package domain;

final class FavorFlow implements PendingAction {

    FavorFlow(Player requester, Player target, int targetIndex) {
    }

    @Override
    public TurnPhase getPhase() {
        return null;
    }

    int getTargetIndex() {
        return -1;
    }
}
