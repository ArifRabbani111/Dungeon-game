# Dungeon Duel

A small turn-based Java console game built to demonstrate object-oriented programming (OOP) concepts. Choose a hero, battle a Goblin, Skeleton, and Dragon, and use attacks, special moves, and items to conquer the dungeon.

## Requirements

- Java Development Kit (JDK) 11 or later

## Run the game

Open a terminal in this project directory and compile and run the game:

```sh
mkdir -p build
javac -d build DungeonGame.java
java -cp build DungeonGame
```

Run the lightweight regression checks with:

```sh
mkdir -p build
javac -d build DungeonGame.java DungeonGameTests.java
java -cp build DungeonGameTests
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
   - **4 — Guard:** reduce the next incoming hit and gain 1 energy.
4. Defeat all three monsters to win. Your hero rests and recovers health between battles.
5. Press **R** after a battle to play again; any other input quits.

The hero starts with two healing potions and a Mystery Elixir. The elixir heals and restores energy.

## Problem and OOP-based solution

### The problem

A turn-based dungeon game must coordinate several kinds of heroes and monsters, each with different health, damage, defenses, elements, and special moves. It must also manage shared rules—such as turn order, item use, energy costs, defeat conditions, and replaying—without duplicating combat logic or allowing invalid actions to corrupt the game state.

### The solution

The game models characters and behavior as cooperating objects:

- `Entity` centralizes shared identity and health behavior. Its private fields and public methods encapsulate state changes.
- `Hero` and `Monster` extend the abstract `Entity` class and provide the common structure for player characters and enemies.
- Concrete classes such as `Warrior`, `Mage`, `Archer`, `Goblin`, `Skeleton`, and `Dragon` specialize damage, defense, elemental effects, and special abilities. Overridden methods let combat resolve through polymorphism rather than a large type-checking block.
- The `Fighter`, `Healable`, and `Item` interfaces define capabilities that different objects can implement. `Battle` can interact with fighters through the shared contract.
- A hero owns an `Inventory<Item>` (composition). The generic inventory manages item storage, while each item implements its own `use()` behavior.
- `Battle` coordinates rounds and actions. A custom exception reports invalid choices, insufficient energy, and empty inventory so the player can retry instead of ending the game unexpectedly.

This structure separates character rules, item behavior, and battle flow. New hero classes, monsters, or items can be added by implementing or extending the existing abstractions, while shared rules remain in one place.

## Project contents

- [DungeonGame.java](DungeonGame.java) — complete game implementation; no external libraries are required.
- [DungeonGameTests.java](DungeonGameTests.java) — dependency-free regression checks for combat and inventory rules.
- [OOP_Report.md](OOP_Report.md) — a detailed report explaining the OOP concepts demonstrated in the game.
- [UML_Diagram.md](UML_Diagram.md) — a Mermaid UML class diagram for the game.

## OOP concepts demonstrated

The source code includes examples of classes and objects, encapsulation, abstraction, inheritance, polymorphism, interfaces, constructors, access modifiers, `static` and `final`, enums, composition, generics, exception handling, nested/inner/anonymous classes, and overrides of `toString()`, `equals()`, and `hashCode()`.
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

## Problem and OOP-based solution

### The problem

A turn-based dungeon game must coordinate several kinds of heroes and monsters, each with different health, damage, defenses, elements, and special moves. It must also manage shared rules—such as turn order, item use, energy costs, defeat conditions, and replaying—without duplicating combat logic or allowing invalid actions to corrupt the game state.

### The solution

The game models characters and behavior as cooperating objects:

- `Entity` centralizes shared identity and health behavior. Its private fields and public methods encapsulate state changes.
- `Hero` and `Monster` extend the abstract `Entity` class and provide the common structure for player characters and enemies.
- Concrete classes such as `Warrior`, `Mage`, `Archer`, `Goblin`, `Skeleton`, and `Dragon` specialize damage, defense, elemental effects, and special abilities. Overridden methods let combat resolve through polymorphism rather than a large type-checking block.
- The `Fighter`, `Healable`, and `Item` interfaces define capabilities that different objects can implement. `Battle` can interact with fighters through the shared contract.
- A hero owns an `Inventory<Item>` (composition). The generic inventory manages item storage, while each item implements its own `use()` behavior.
- `Battle` coordinates rounds and actions. A custom exception reports invalid choices, insufficient energy, and empty inventory so the player can retry instead of ending the game unexpectedly.

This structure separates character rules, item behavior, and battle flow. New hero classes, monsters, or items can be added by implementing or extending the existing abstractions, while shared rules remain in one place.

## Project contents

- [DungeonGame.java](DungeonGame.java) — complete game implementation; no external libraries are required.
- [OOP_Report.md](OOP_Report.md) — a detailed report explaining the OOP concepts demonstrated in the game.

## OOP concepts demonstrated

The source code includes examples of classes and objects, encapsulation, abstraction, inheritance, polymorphism, interfaces, constructors, access modifiers, `static` and `final`, enums, composition, generics, exception handling, nested/inner/anonymous classes, and overrides of `toString()`, `equals()`, and `hashCode()`.
