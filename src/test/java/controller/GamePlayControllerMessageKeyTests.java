package controller;

import domain.DefuseResult;
import domain.DrawStatus;
import domain.PlayFailure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GamePlayControllerMessageKeyTests {

    // GPC-MSG-01
    @ParameterizedTest
    @EnumSource(DrawStatus.class)
    public void DrawMessageKeys_ForEveryDrawStatus_HaveAMessage(DrawStatus status) {
        assertTrue(GamePlayController.DRAW_MESSAGE_KEYS.containsKey(status));
    }

    // GPC-MSG-02
    @ParameterizedTest
    @EnumSource(value = PlayFailure.class, names = "NONE", mode = EnumSource.Mode.EXCLUDE)
    public void PlayFailureMessageKeys_ForEveryFailure_HaveAMessage(PlayFailure failure) {
        assertTrue(GamePlayController.PLAY_FAILURE_MESSAGE_KEYS.containsKey(failure));
    }

    // GPC-MSG-03
    @Test
    public void PlayFailureMessageKeys_ForNone_HaveNoMessage() {
        assertFalse(GamePlayController.PLAY_FAILURE_MESSAGE_KEYS.containsKey(PlayFailure.NONE));
    }

    // GPC-MSG-04
    @ParameterizedTest
    @EnumSource(DefuseResult.class)
    public void DefuseMessageKeys_ForEveryDefuseResult_HaveAMessage(DefuseResult result) {
        assertTrue(GamePlayController.DEFUSE_MESSAGE_KEYS.containsKey(result));
    }
}
