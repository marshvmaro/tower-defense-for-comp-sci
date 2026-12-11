# CS 3.3.0 My Game

**Unit:** 2D Games with JavaFX
**Project length:** 2 weeks (10 class periods)
**Before this:** CS 3.2.1 Start JavaFX and CS 3.2.2 Introduction to Games with JavaFX
**Goal:** Design your own 2D game, then build it **one small iteration at a time**: plan → code → test → playtest → improve.

![The sample game, Catch the Stars: a basket at the bottom catches falling yellow stars; Score and Lives at the top](docs/sample-game.png)

*The sample game, Catch the Stars, is included so you can see how a whole game fits together. Your game will be your own.*

---

## What you get

The project comes with a small **game framework** that does the boring parts, so you can spend your time on the game.

| Package / file | What it does | Do you edit it? |
|---|---|---|
| `game/MyGame.java` | **Your game.** Rules, objects, score, drawing | **Yes - this is your project** |
| `game/Launcher.java` | `main` - click **Run** here | Only to try the sample game |
| `game/` (new files) | Your own classes: `Player`, `Enemy`, `Coin` ... | **Yes - add as many as you need** |
| `game/engine/` | The window, game loop, keyboard and mouse, title / pause / game-over screens, score | **No** (the autograder checks it still works) |
| `game/example/` | The sample game, Catch the Stars | No - read it, learn from it |
| `GAME-DESIGN.md` | Your game's plan: idea, MVP, iteration plan, playtest notes | **Yes - fill it in on Day 1, keep it updated** |
| `src/test/java/game/` | **Your tests** of your game's logic | **Yes - at least 3 tests** |

### How a game works with the framework

Your `MyGame` **extends** `Game` and fills in five methods. The framework calls them for you.

| Method | When the framework calls it | What you write there |
|---|---|---|
| `getTitle()` | title screen and window | your game's name |
| `getInstructions()` | title screen | a few short lines: how to play |
| `reset()` | every time a game starts | create the player, empty your lists, set lives and timers |
| `update(seconds, input)` | ~60 times a second while playing | move things, check collisions, score, call `gameOver()` |
| `render(gc)` | ~60 times a second | draw everything, back to front |

The framework switches screens for you:

```
 TITLE ──ENTER──▶ PLAYING ──gameOver()──▶ GAME OVER ──ENTER──▶ PLAYING (new game)
                   │   ▲                     │
                   P   P                    ESC ──▶ TITLE
                   ▼   │
                  PAUSED
```

Every thing in your game (the player, enemies, coins, bullets, walls) should be its **own class that extends `GameObject`**. A `GameObject` already has `x`, `y`, `width`, `height`, a velocity (`vx`, `vy`), and methods like `move`, `intersects`, `contains`, `keepInside`, `isOffScreen`, and `destroy`.

## Get started (Day 1)

1. In VS Code, choose **File → Open Folder…** and open this project's folder (clone your repo first). Click **Yes, I trust the authors**. Wait for **Java: Ready**.
2. Open `src/main/java/game/Launcher.java` and click **Run** above `main`. You'll see the title screen for "My Game". Press **ENTER** — it says "Your game goes here". Close the window.
3. **Play the sample game:** in `Launcher.java`, put `//` in front of the `MyGame` line and remove the `//` from the `CatchTheStars` line. Run it. Then switch them back.
4. Read `game/example/CatchTheStars.java`, `Basket.java`, and `Star.java`. They're short.
5. Fill in **`GAME-DESIGN.md`**: your idea, your **MVP** (the smallest version that is a game), and your iteration plan.

## The 10-day plan

| Day | Goal | Branch |
|---|---|---|
| 1 | Brainstorm, pick an idea, fill in `GAME-DESIGN.md`, play the sample | `main` |
| 2 | **Iteration 1 - MVP:** something to control, a goal, a way to lose | `iter-1-mvp` |
| 3 | Finish the MVP. Write your first tests. Merge into `main` | `iter-1-mvp` |
| 4 | **Iteration 2:** one new feature from your plan | `iter-2-...` |
| 5 | Finish iteration 2, test, merge | `iter-2-...` |
| 6 | **Playtest day:** classmates play your game and fill in a feedback form | `main` |
| 7 | **Iteration 3:** the most important fix or feature from playtesting | `iter-3-...` |
| 8 | Finish iteration 3, test, merge | `iter-3-...` |
| 9 | **Iteration 4:** polish and bug fixes. Update `GAME-DESIGN.md` | `iter-4-...` |
| 10 | **Showcase:** final push, play each other's games | `main` |

## Every iteration, the same loop

1. **Plan** — pick ONE feature from your plan. Write it in `GAME-DESIGN.md`.
2. **Branch** — create a branch for it: in VS Code, click the branch name at the bottom-left → **Create new branch…** → `iter-2-enemies`.
3. **Code in small steps** — make one small change, **Run**, and when it works, **commit** with a message that says what changed (`Enemies move toward the player`). Many small commits, not one giant one.
4. **Test** — run your tests (beaker icon) and play the game. Add a test for the new rule.
5. **Merge** — switch to `main`, then **Source Control → ⋯ → Branch → Merge…** and pick your iteration branch. **Sync / Push**.
6. **Reflect** — mark the iteration "Done" in `GAME-DESIGN.md`. What's next?

> Keep `main` working. If an iteration goes badly, you can always go back to `main`.

## Using the framework

**Make a kind of object:**

```java
public class Coin extends GameObject {
    public static final double SIZE = 20;

    public Coin(double x, double y) {
        super(x, y, SIZE, SIZE);          // position and size
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.GOLD);
        gc.fillOval(x, y, width, height);
    }
}
```

**Read the keyboard and mouse** (in `update`):

| Code | True when… | Use it for |
|---|---|---|
| `input.isDown(KeyCode.LEFT, KeyCode.A)` | **every frame** the key is held | moving, aiming |
| `input.wasPressed(KeyCode.SPACE)` | **only the frame** the key went down | jumping, shooting once |
| `input.horizontal()` / `input.vertical()` | -1, 0, or +1 from arrows / WASD | `vx = SPEED * input.horizontal();` |
| `input.wasClicked()`, `getMouseX()`, `getMouseY()` | the mouse was just clicked | clicking on things |

**Lots of the same thing — use a list:**

```java
private final List<Coin> coins = new ArrayList<>();      // a field in MyGame

// in update:
for (Coin coin : coins) {
    if (coin.intersects(player)) {
        coin.destroy();
        addScore(10);
    }
}
coins.removeIf(c -> !c.isAlive());                       // take the destroyed ones out
```

**Other helpers in `Game`:** `addScore(points)`, `getScore()`, `gameOver()`, `random(min, max)`, `drawText(gc, text, x, y, size, color)`, `drawCenteredText(gc, text, y, size, color)`, and the screen size `WIDTH` and `HEIGHT`.

**Something should happen every few seconds?** Use a timer:

```java
spawnTimer += seconds;
if (spawnTimer >= SPAWN_SECONDS) {
    spawnTimer -= SPAWN_SECONDS;
    coins.add(new Coin(random(0, WIDTH - Coin.SIZE), 0));
}
```

## Writing your tests

Put your tests in `src/test/java/game/` (start in `MyGameTest.java`). Test the **rules** of your game — no window needed:

```java
@Test
void playerMovesRightWhileRightIsHeld() {
    Player player = new Player(100, 300);
    Input input = new Input();
    input.press(KeyCode.RIGHT);                 // pretend the key is held
    player.update(0.5, input);                  // half a second
    assertEquals(100 + Player.SPEED * 0.5, player.getX(), 0.001);
}
```

Good things to test: an object moves `speed × seconds`; the player can't leave the screen; touching a coin adds score; losing all lives ends the game. See `src/test/java/game/example/` for more examples.

## Grading

**Autograder (100 points)** — runs every time you push:

| Points | Item | What it checks |
|---|---|---|
| 20 | Game design document | `GAME-DESIGN.md` has no `(write here)` left and the MVP lists at least 3 requirements |
| 40 | Your game runs | the framework still works; your game has its own title; it plays for 10 seconds (with keys held and mouse clicks) without crashing; something on screen moves or changes |
| 40 | Your own tests | at least 3 tests in `src/test/java/game/`, all passing |

**Rubric** — half of the rubric is **original work**: in a 5-minute code walkthrough, you explain your code to your teacher in your own words — what each part does, why it's there, and what would change if you changed a number. If you can't explain the code, it doesn't count as your work, even if it runs. Getting help from a classmate, a website, or a tutorial is fine **if** you credit it in `GAME-DESIGN.md` section 8 **and** you understand it well enough to explain it.

> **No AI-generated code.** Before your project is graded, you sign an Original Work Attestation that your code is your own and not generated by AI (ChatGPT, GitHub Copilot, Gemini, Claude, or any other AI tool). **AI-generated code receives a zero (0) for the entire project.**

The rest of the rubric covers the game itself (the MVP and iteration features, polish, playtesting), your classes and code style (names, constants, methods), and your Git history (a branch per iteration, small commits, clear messages).

## Keep it small: game ideas that fit in 2 weeks

| Idea | Core mechanic |
|---|---|
| Catch / collect | move to catch falling things, avoid bad ones |
| Dodge | survive as long as you can |
| Shooter | move and shoot at enemies that come toward you |
| Paddle | Pong or Breakout: bounce a ball |
| Maze / chase | reach the goal, avoid the chaser |
| Clicker / whack-a-mole | click targets before they disappear |
| Jumper | jump over obstacles that scroll toward you |

A **small game that works and feels good** beats a big game that isn't finished.

## Working in GitHub Codespaces (optional)

A codespace has **no screen**, so the game window can't open there — clicking Run fails. Your tests and the autograder checks still work. Play your game on a lab computer.

## Troubleshooting

| Problem | Fix |
|---|---|
| `JavaFX runtime components are missing` | Run **Launcher.java**. |
| Keys do nothing | Click inside the game window first. Check you read `input` in `update` and pass it to your player. |
| Something moves too fast or too slow | Multiply speeds by `seconds`. Speeds are pixels **per second**. |
| Things leave a smeared trail | Fill the background **first** in `render`. |
| `NullPointerException` in `update` or `render` | An object was never created. Create it in `reset()`, not only in a field. |
| `ConcurrentModificationException` | Don't add or remove from a list while looping over it. Use `destroy()` + `removeIf` after the loop; add new objects to a second list and `addAll` after. |
| Autograder: "looked the same after 0.5 seconds and after 5 seconds" | Make something move or change on its own or with the arrow keys / WASD / SPACE / clicks. |
| Autograder: "crashed after N seconds" | The message shows the line in your code. Play your game that long and do the same things. |

## References

- [JavaFX 21 API](https://openjfx.io/javadoc/21/) — [GraphicsContext](https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/canvas/GraphicsContext.html), [Color](https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/paint/Color.html), [KeyCode](https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/input/KeyCode.html)
- [ArrayList (Java 17)](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/ArrayList.html) — `add`, [`removeIf`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/ArrayList.html#removeIf(java.util.function.Predicate)), `size`
- [Using Git source control in VS Code](https://code.visualstudio.com/docs/sourcecontrol/overview)
