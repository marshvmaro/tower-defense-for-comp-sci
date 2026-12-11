package game.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.engine.Input;

/** Tests the RULES of the sample game: catching scores, missing costs a life, 0 lives ends it. */
class CatchTheStarsTest {

    private CatchTheStars game;
    private final Input noKeys = new Input();

    @BeforeEach
    void newGame() {
        game = new CatchTheStars();
        game.startNewGame();
    }

    @Test
    void starFallsBySpeedTimesSeconds() {
        Star star = new Star(100, 200);
        double startY = star.getY();
        star.update(0.5);
        assertEquals(startY + 100, star.getY(), 0.001);
    }

    @Test
    void catchingAStarScoresOnePoint() {
        Basket basket = game.getBasket();
        // put a star right on top of the basket
        Star star = new Star(basket.getX() + 10, 0);
        star.setPosition(basket.getX() + 10, basket.getY());
        game.addStar(star);

        game.update(0.01, noKeys);

        assertEquals(1, game.getScore());
        assertTrue(game.getStars().isEmpty(), "A caught star should be removed.");
    }

    @Test
    void missingAStarCostsALife() {
        Star star = new Star(0, 0);
        star.setPosition(0, CatchTheStars.HEIGHT + 1);   // already below the bottom
        game.addStar(star);

        game.update(0.01, noKeys);

        assertEquals(CatchTheStars.STARTING_LIVES - 1, game.getLives());
    }

    @Test
    void gameEndsWhenAllLivesAreGone() {
        for (int i = 0; i < CatchTheStars.STARTING_LIVES; i++) {
            Star star = new Star(0, 0);
            star.setPosition(0, CatchTheStars.HEIGHT + 1);
            game.addStar(star);
        }
        assertFalse(game.isGameOver());
        game.update(0.01, noKeys);
        assertTrue(game.isGameOver());
    }
}
