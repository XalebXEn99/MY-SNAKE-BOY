# My Snake Boy

A Snake game agent built for the WITS Snake competition. The agent uses **A\* pathfinding** to navigate a 50x50 grid, collecting apples while avoiding obstacles, zombies, other snakes, and its own body.

## Project Structure

```
My snake boy/
  src/
    MyAgent.java        # Main agent source code
  lib/
    SnakeRunner.jar     # Game engine library
  bin/                  # Compiled class files
  MyAgent.java          # Duplicate of src/MyAgent.java (root copy)
```

## Prerequisites

- **Java Development Kit (JDK) 8 or later**
- The `SnakeRunner.jar` must be present in the `lib/` directory

## How to Run

### Option 1: Command Line

Compile and run from the project root:

```bash
# Compile
javac -cp "lib/SnakeRunner.jar" -d bin src/MyAgent.java

# Run in development mode (visualiser opens so you can watch the snake play)
java -cp "bin;lib/SnakeRunner.jar" MyAgent -develop
```

> On Linux/macOS, replace the semicolon (`;`) in the classpath with a colon (`:`):
> ```bash
> java -cp "bin:lib/SnakeRunner.jar" MyAgent -develop
> ```

### Option 2: VS Code

1. Open the project folder in VS Code with the **Java Extension Pack** installed.
2. Use the launch configuration named **"Launch MyAgent"** (already configured in `.vscode/launch.json`).
3. Press **F5** to compile and run.

## How It Works

- The agent reads game state from stdin each turn: apple position, obstacle lines, zombie lines, and all snake positions.
- It runs an **A\* search** (`Abyeol`) toward the apple using Manhattan distance as the heuristic.
- A direction-lock mechanism (`showmethewayboss`) prevents the snake from reversing into itself.
- Edge detection (`CheckEdges`) handles boundary cases where the snake is against a wall.
- A **fallback** greedy move is used when A\* cannot find a path.
- Zombies are treated as high-priority obstacles with extra buffer points around their heads.

## Controls

The snake is fully autonomous. Once launched, it plays the game on its own until it loses or the game ends.
