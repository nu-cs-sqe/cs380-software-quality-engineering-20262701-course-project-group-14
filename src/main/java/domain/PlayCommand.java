package domain;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

public final class PlayCommand {
    private final int firstHandIndex;
    private final OptionalInt secondHandIndex;
    private final OptionalInt targetPlayerIndex;
    private final OptionalInt thirdHandIndex;
    private final CardType requestedCard;

    private PlayCommand(
            int firstHandIndex,
            OptionalInt secondHandIndex,
            OptionalInt targetPlayerIndex
    ) {
        this(firstHandIndex, secondHandIndex, targetPlayerIndex, OptionalInt.empty(), null);
    }

    private PlayCommand(
            int firstHandIndex,
            OptionalInt secondHandIndex,
            OptionalInt targetPlayerIndex,
            OptionalInt thirdHandIndex,
            CardType requestedCard
    ) {
        this.firstHandIndex = firstHandIndex;
        this.secondHandIndex = secondHandIndex;
        this.targetPlayerIndex = targetPlayerIndex;
        this.thirdHandIndex = thirdHandIndex;
        this.requestedCard = requestedCard;
    }

    public static PlayCommand single(int handIndex) {
        requireNonNegativeHandIndex(handIndex);
        return new PlayCommand(
                handIndex,
                OptionalInt.empty(),
                OptionalInt.empty()
        );
    }

    public static PlayCommand targeted(
            int handIndex,
            int targetPlayerIndex
    ) {
        requireNonNegativeHandIndex(handIndex);
        requireNonNegativeTargetPlayerIndex(targetPlayerIndex);
        return new PlayCommand(
                handIndex,
                OptionalInt.empty(),
                OptionalInt.of(targetPlayerIndex)
        );
    }

    public static PlayCommand pair(
            int firstHandIndex,
            int secondHandIndex,
            int targetPlayerIndex
    ) {
        requireNonNegativeHandIndex(firstHandIndex);
        requireNonNegativeSecondHandIndex(secondHandIndex);
        requireNonNegativeTargetPlayerIndex(targetPlayerIndex);
        return new PlayCommand(
                firstHandIndex,
                OptionalInt.of(secondHandIndex),
                OptionalInt.of(targetPlayerIndex)
        );
    }

    public static PlayCommand triple(
            int firstHandIndex,
            int secondHandIndex,
            int thirdHandIndex,
            int targetPlayerIndex,
            CardType requestedCard
    ) {
        requireNonNegativeHandIndex(firstHandIndex);
        requireNonNegativeSecondHandIndex(secondHandIndex);
        if (thirdHandIndex < 0) {
            throw new IllegalArgumentException(
                    "Third hand index must not be negative."
            );
        }
        requireNonNegativeTargetPlayerIndex(targetPlayerIndex);
        return new PlayCommand(
                firstHandIndex,
                OptionalInt.of(secondHandIndex),
                OptionalInt.of(targetPlayerIndex),
                OptionalInt.of(thirdHandIndex),
                Objects.requireNonNull(requestedCard, "Requested card must not be null.")
        );
    }

    public int getFirstHandIndex() {
        return firstHandIndex;
    }

    public OptionalInt getSecondHandIndex() {
        return secondHandIndex;
    }

    public OptionalInt getThirdHandIndex() {
        return thirdHandIndex;
    }

    public Optional<CardType> getRequestedCard() {
        return Optional.ofNullable(requestedCard);
    }

    public OptionalInt getTargetPlayerIndex() {
        return targetPlayerIndex;
    }

    private static void requireNonNegativeHandIndex(int handIndex) {
        if (handIndex < 0) {
            throw new IllegalArgumentException(
                    "Hand index must not be negative."
            );
        }
    }

    private static void requireNonNegativeTargetPlayerIndex(
            int targetPlayerIndex
    ) {
        if (targetPlayerIndex < 0) {
            throw new IllegalArgumentException(
                    "Target player index must not be negative."
            );
        }
    }

    private static void requireNonNegativeSecondHandIndex(
            int secondHandIndex
    ) {
        if (secondHandIndex < 0) {
            throw new IllegalArgumentException(
                    "Second hand index must not be negative."
            );
        }
    }
}
