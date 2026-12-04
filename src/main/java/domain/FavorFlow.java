package domain;

final class FavorFlow implements PendingAction {
    private final Player requester;
    private final Player target;
    private final int targetIndex;

    FavorFlow(Player requester, Player target, int targetIndex) {
        this.requester = requester;
        this.target = target;
        this.targetIndex = targetIndex;
    }

    @Override
    public TurnPhase getPhase() {
        return TurnPhase.AWAITING_FAVOR_GIFT;
    }

    int getTargetIndex() {
        return targetIndex;
    }
}
