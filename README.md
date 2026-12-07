# Dungeon Duel

A small turn-based Java console game built to demonstrate object-oriented programming (OOP) concepts. Choose a hero, battle a Goblin, Skeleton, and Dragon, and use attacks, special moves, and items to conquer the dungeon.

## Requirements

- Java Development Kit (JDK) 11 or later

## Run the game

Open a terminal in this project directory and compile and run the game:

```sh
javac DungeonGame.java
java DungeonGame
```

With Java 11 or later, you can also run the source file directly:

```sh
java DungeonGame.java
```

## How to play

1. Press **Enter** at the title screen to start, or **Q** to quit.
2. Enter a hero name and choose a class:
   - **Warrior** — sturdy, with armor that reduces incoming damage.
   - **Mage** — lower health, but fire attacks deal increased damage.
   - **Archer** — balanced health and a special double shot.
3. On each turn, select an action:
   - **1 — Attack:** deal damage and build energy.
   - **2 — Special:** use a class-specific move; specials cost 3 energy.
   - **3 — Use item:** consume the next item in your inventory to heal or gain energy.
4. Defeat all three monsters to win. Your hero rests and recovers health between battles.
5. Press **R** after a battle to play again; any other input quits.

The hero starts with two healing potions and a Mystery Elixir. The elixir heals and restores energy.

## Project contents

- [DungeonGame.java](DungeonGame.java) — complete game implementation; no external libraries are required.
- [OOP_Report.md](OOP_Report.md) — a detailed report explaining the OOP concepts demonstrated in the game.

## OOP concepts demonstrated

The source code includes examples of classes and objects, encapsulation, abstraction, inheritance, polymorphism, interfaces, constructors, access modifiers, `static` and `final`, enums, composition, generics, exception handling, nested/inner/anonymous classes, and overrides of `toString()`, `equals()`, and `hashCode()`.
