# Game Design

Fill in every write here with a few words or one sentence. Keep this file up to date as your game changes - it is part of your grade, and the autograder checks that it is filled in.

## 1. The idea

- **Game title:** Tower Defense
- **One-sentence pitch:** Defend your castle from enemies following a path with colors.
  - *Example: "Catch falling stars in a basket before three of them hit the ground."*
- **Inspired by:** Other Tower Defense games  *(a game you know, or "my own idea")*

## 2. How it plays

- **The player controls:** Where the colors go on the map and when to buy them.
- **Controls (keys / mouse):** Mouse.
- **Goal - how you score or win:** Winning against the waves of enemies.
- **Challenge - what makes it hard:** Have to manage what you spend money on and where to put towers to defend effectively.
- **How you lose (game over):** Enough enemies reach your castle.

## 3. MVP - the smallest version that is a game (Iteration 1)

List 3 to 5 must-have requirements. Each one should be testable - you can tell if it works or not.

1. Enemies have a path.
2. Towers can be placed on a grid.
3. Towers hit enemies in range.
4. Enemies damage the castle.

## 4. Iteration plan

One new feature per iteration, each on its own branch. Mark "Done?" with the date when it's merged into main.

| Iteration | Feature | Branch name | Done? |
|---|---|---|---|
| 1 | MVP (section 3) | iter-1-mvp | Done |
| 2 | Enemies show health | iter-2-health | Done |
| 3 | Waves of enemies so that gameplay gets harder | iter-3-waves | Done |
| 4 | Different enemies | iter-4-enemyTypes | Not Done |

## 5. Someday ideas (only if there's time)

- Different Enemies that look different

## 6. Classes

| Class | Extends | What it is |
|---|---|---|
| MyGame | Game | the whole game: rules, score, game over |
| Enemy | GameObject | The enemies that are following the path and have health |
| Waves | Nothing | Calculates how many enemies to spawn and how fast |
| Castle | GameObject | The thing the enemies are going toward to attack |

## 7. Playtest notes

| Date | Tester | What they said | What I changed |
|---|---|---|---|
| 12/15/26 | David Wetter | I want to see the health of the enemy as a health bar | Added a health bar instead of a number |

## 8. Sources and credits

None

*Write "None", or name each source (a classmate, a website, a tutorial), what you used it for, and where it is in your code. Using sources is fine - not saying so is not. AI-generated code is not allowed: it receives a zero (0) for the whole project.*
