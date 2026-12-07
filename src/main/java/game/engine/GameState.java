package game.engine;

/**
 * The screens a game moves between. The framework switches them for you:
 *
 *   TITLE --ENTER/SPACE--> PLAYING --gameOver()--> GAME_OVER --ENTER--> PLAYING
 *                            |  ^                      |
 *                            P  P                     ESC --> TITLE
 *                            v  |
 *                           PAUSED
 *
 * Framework file - you don't need to change it.
 */
public enum GameState {
    TITLE, PLAYING, PAUSED, GAME_OVER
}
