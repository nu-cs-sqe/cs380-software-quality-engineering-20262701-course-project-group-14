package controller;

/** A view that hides the table until the next player is ready to take over. */
public interface HandoffViewPort {
    void showHandoff(String nextPlayerName, Runnable onReady);
}
