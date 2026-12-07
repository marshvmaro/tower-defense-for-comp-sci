package game;

import game.engine.GameApp;

/**
 * Starts the game. Click "Run" above main() to play.
 *
 * Want to see an example first? Put // in front of the MyGame line, take the // off the
 * CatchTheStars line, click Run ... then switch them back. (Push it with MyGame - the autograder plays MyGame.)
 */
public class Launcher {
    public static void main(String[] args) {
        GameApp.run(MyGame::new, args);
        // GameApp.run(game.example.CatchTheStars::new, args);   // the sample game
    }
}
