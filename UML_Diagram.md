# Dungeon Duel — UML Class Diagram

```mermaid
classDiagram
    direction TB

    class DungeonGame {
        +main(String[] args)
    }

    class GameSession {
        -Scanner input
        +GameSession(Scanner input)
        +run() void
        -showTitleScreen() boolean
        -createHero() Hero
        -showEndScreen(boolean, Hero, int) void
        -readLine() String
    }

    class Element {
        <<enumeration>>
        PHYSICAL
        FIRE
        ICE
        -double multiplier
        +getMultiplier() double
    }

    class InvalidActionException {
        <<exception>>
        -long serialVersionUID$ = 1
        +InvalidActionException(String)
    }

    class Fighter {
        <<interface>>
        +getName() String
        +isAlive() boolean
        +takeDamage(int amount) void
    }

    class Healable {
        <<interface>>
        +heal(int amount) void
        +rest() void
    }

    class Item {
        <<interface>>
        +label() String
        +use(Hero hero) void
    }

    class Inventory~T~ {
        -List~T~ items
        +add(T item) void
        +take() T
        +size() int
    }

    class Potion {
        -int amount
        +Potion(int amount)
        +label() String
        +use(Hero hero) void
    }

    class Entity {
        <<abstract>>
        -int created$
        -String name
        -int maxHp
        -int hp
        #Random rng
        #Entity(String name, int maxHp)
        +getCreated()$ int
        +getName() String
        +isAlive() boolean
        +takeDamage(int amount) void
        +getHp() int
        +getMaxHp() int
        #restore(int amount) void
        #baseDamage()* int
        #element() Element
        +attack(Fighter target) void
        +attack(Fighter target, int bonus) void
        +toString() String
        +equals(Object o) boolean
        +hashCode() int
    }

    class Hero {
        <<abstract>>
        +SPECIAL_COST$ int
        +MAX_ENERGY$ int
        -int energy
        -boolean usingSpecial
        -boolean guarding
        -Inventory~Item~ bag
        #Hero(String name, int maxHp)
        +heal(int amount) void
        +attack(Fighter target, int bonus) void
        +takeDamage(int amount) void
        +guard() void
        +useSpecial(Fighter target) void
        +useItem() void
        #special(Fighter target)* void
        +gainEnergy(int amount) void
        +getEnergy() int
        +getBag() Inventory~Item~
        +toString() String
    }

    class Warrior {
        +Warrior(String name)
        #baseDamage() int
        +takeDamage(int amount) void
        #special(Fighter target) void
    }

    class Mage {
        +Mage(String name)
        #baseDamage() int
        #element() Element
        #special(Fighter target) void
    }

    class Archer {
        +Archer(String name)
        #baseDamage() int
        #special(Fighter target) void
    }

    class Monster {
        <<abstract>>
        #Monster(String name, int maxHp)
        taunt()* String
    }

    class Goblin {
        +Goblin()
        #baseDamage() int
        taunt() String
    }

    class Skeleton {
        +Skeleton()
        #baseDamage() int
        #element() Element
        taunt() String
    }

    class Dragon {
        <<final>>
        +Dragon()
        #baseDamage() int
        #element() Element
        taunt() String
    }

    class Battle {
        -Hero hero
        -List~Monster~ monsters
        -Scanner in
        -int turn
        -boolean aborted
        +Battle(Hero hero, List~Monster~ monsters, Scanner in)
        +play() boolean
        +getTurns() int
        -playerTurn(Monster target) void
    }

    class Round {
        +start() void
    }

    %% Core relationships
    DungeonGame ..> GameSession : starts
    GameSession ..> Battle : creates
    GameSession ..> Hero : creates
    GameSession ..> Monster : creates

    Entity ..|> Fighter : implements
    Hero --|> Entity : inherits
    Hero ..|> Healable : implements
    Monster --|> Entity : inherits

    Inventory ..> Item : stores bounded items
    Potion ..|> Item : implements
    Hero *-- Inventory~Item~ : composition

    Warrior --|> Hero : inherits
    Mage --|> Hero : inherits
    Archer --|> Hero : inherits

    Goblin --|> Monster : inherits
    Skeleton --|> Monster : inherits
    Dragon --|> Monster : inherits

    Battle *-- Round : nested inner class
    Battle o-- Hero : has
    Battle o-- Monster : has many

    Entity ..> Element : uses
    Mage ..> Element : FIRE
    Skeleton ..> Element : ICE
    Dragon ..> Element : FIRE

    Inventory ..> InvalidActionException : throws
    Hero ..> InvalidActionException : throws
    Battle ..> InvalidActionException : handles

    note for Entity "Abstract base class with shared\nname, health, damage, and Object methods"
    note for Hero "Composition: owns an Inventory<Item>"
    note for Battle "Coordinates turns and interacts\nwith Hero and Monster objects"
