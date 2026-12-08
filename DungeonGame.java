import java.util.*;

/**
 * DUNGEON DUEL - a tiny turn-based console game that demonstrates every core OOP concept.
 *
 * Run:  javac DungeonGame.java && java DungeonGame     (or simply: java DungeonGame.java)
 *
 * OOP concepts are tagged in comments with  [CONCEPT].
 * Concepts covered: Class/Object, Encapsulation, Abstraction (abstract class + interface),
 * Inheritance, Polymorphism (overriding + overloading + dynamic dispatch), Constructors,
 * this/super, static, final, Enums, Composition, Generics, Exceptions, Nested/Inner/Anonymous
 * classes, Default interface methods, Access modifiers, Object methods (toString/equals/hashCode).
 */
public class DungeonGame {

    // [CONCEPT] Enum - a fixed set of constants that can carry data and behavior
    enum Element {
        PHYSICAL(1.0), FIRE(1.4), ICE(1.2);

        private final double multiplier;               // [CONCEPT] final field

        Element(double multiplier) { this.multiplier = multiplier; }
        public double getMultiplier() { return multiplier; }
    }

    // [CONCEPT] Custom (checked) exception - inheritance applied to error handling
    static class InvalidActionException extends Exception {
        private static final long serialVersionUID = 1L;

        InvalidActionException(String message) { super(message); }
    }

    // [CONCEPT] Interface - pure abstraction: a contract with no state
    interface Fighter {
        String getName();
        boolean isAlive();
        void takeDamage(int amount);
    }

    // [CONCEPT] Interface with a default method
    interface Healable {
        void heal(int amount);
        default void rest() { heal(10); }
    }

    interface Item {
        String label();
        void use(Hero hero);
    }

    // [CONCEPT] Generics with a bounded type parameter
    static class Inventory<T extends Item> {
        private final List<T> items = new ArrayList<>();

        void add(T item) { items.add(item); }

        T take() throws InvalidActionException {
            if (items.isEmpty()) throw new InvalidActionException("Your bag is empty!");
            return items.remove(0);
        }

        int size() { return items.size(); }
    }

    // [CONCEPT] Class implementing an interface
    static class Potion implements Item {
        private final int amount;
        Potion(int amount) { this.amount = amount; }
        @Override public String label() { return "Potion"; }
        @Override public void use(Hero hero) { hero.heal(amount); }
    }

    // [CONCEPT] Abstract class - partially implemented base type, cannot be instantiated
    static abstract class Entity implements Fighter {
        private static int created = 0;                // [CONCEPT] static (class-level) state

        private final String name;                     // [CONCEPT] Encapsulation: private fields,
        private final int maxHp;                       //           exposed only via methods
        private int hp;
        protected final Random rng = new Random();     // [CONCEPT] protected: visible to subclasses

        protected Entity(String name, int maxHp) {     // [CONCEPT] Constructor
            this.name = name;                          // [CONCEPT] this keyword
            this.maxHp = maxHp;
            this.hp = maxHp;
            created++;
        }

        public static int getCreated() { return created; }

        @Override public String getName() { return name; }
        @Override public boolean isAlive() { return hp > 0; }
        @Override public void takeDamage(int amount) {
            if (amount > 0) hp = Math.max(0, hp - amount);
        }

        public int getHp() { return hp; }
        public int getMaxHp() { return maxHp; }
        protected void restore(int amount) {
            if (amount > 0) hp = Math.min(maxHp, hp + amount);
        }

        // [CONCEPT] Abstract method - every subclass MUST define its own version
        protected abstract int baseDamage();

        // Default behavior that subclasses may override
        protected Element element() { return Element.PHYSICAL; }

        // [CONCEPT] Method overloading (compile-time polymorphism): same name, different parameters
        public void attack(Fighter target) { attack(target, 0); }

        public void attack(Fighter target, int bonus) {
            int dmg = (int) ((baseDamage() + bonus) * element().getMultiplier());
            target.takeDamage(dmg);
            String tag = element() == Element.PHYSICAL ? "" : " [" + element() + "]";
            System.out.println("  " + name + " hits " + target.getName() + " for " + dmg + tag + "!");
        }

        // [CONCEPT] Overriding Object methods
        @Override public String toString() {
            String bar = "#".repeat(Math.max(0, hp * 20 / maxHp));
            return String.format("%-9s %-8s HP %3d/%-3d |%-20s|",
                    getClass().getSimpleName(), name, hp, maxHp, bar);
        }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            return name.equals(((Entity) o).name);
        }

        @Override public int hashCode() { return Objects.hash(getClass(), name); }
    }

    // [CONCEPT] Inheritance + multiple interfaces: Hero IS-A Entity and IS-A Healable
    static abstract class Hero extends Entity implements Healable {
        static final int SPECIAL_COST = 3;
        static final int MAX_ENERGY = 6;

        private int energy = 0;
        private boolean usingSpecial = false;
        private boolean guarding = false;
        private final Inventory<Item> bag = new Inventory<>();   // [CONCEPT] Composition (HAS-A)

        protected Hero(String name, int maxHp) {
            super(name, maxHp);                                  // [CONCEPT] super(...) constructor call
            bag.add(new Potion(25));
            bag.add(new Potion(25));
        }

        @Override public void heal(int amount) {
            int restored = Math.min(Math.max(0, amount), getMaxHp() - getHp());
            restore(amount);
            if (restored == 0) {
                System.out.println("  " + getName() + " is already at full health.");
            } else {
                System.out.println("  " + getName() + " recovers " + restored + " HP.");
            }
        }

        // [CONCEPT] Overriding + super: extend the parent's behavior instead of replacing it
        @Override public void attack(Fighter target, int bonus) {
            super.attack(target, bonus);
            if (!usingSpecial) gainEnergy(1);
        }

        @Override public void takeDamage(int amount) {
            if (guarding) {
                guarding = false;
                int reduced = Math.max(1, (amount + 1) / 2);
                System.out.println("  " + getName() + " guards and reduces the hit from "
                        + amount + " to " + reduced + " damage!");
                super.takeDamage(reduced);
                return;
            }
            super.takeDamage(amount);
        }

        public void guard() {
            guarding = true;
            gainEnergy(1);
            System.out.println("  " + getName() + " braces for the next attack and gains 1 energy.");
        }

        public void useSpecial(Fighter target) throws InvalidActionException {
            if (energy < SPECIAL_COST)
                throw new InvalidActionException("Not enough energy (" + energy + "/" + SPECIAL_COST + ").");
            energy -= SPECIAL_COST;
            usingSpecial = true;
            try {
                special(target);
            } finally {
                usingSpecial = false;
            }
        }

        public void useItem() throws InvalidActionException {
            Item item = bag.take();
            System.out.println("  " + getName() + " uses " + item.label() + ".");
            item.use(this);
        }

        protected abstract void special(Fighter target);   // each class has a unique special move

        public void gainEnergy(int amount) {
            if (amount > 0) energy = Math.min(MAX_ENERGY, energy + amount);
        }
        public int getEnergy() { return energy; }
        public Inventory<Item> getBag() { return bag; }

        @Override public String toString() {
            return super.toString() + " EN " + energy + " | Items " + bag.size();
        }
    }

    // [CONCEPT] Concrete subclasses - each one overrides the abstract methods differently
    static class Warrior extends Hero {
        Warrior(String name) { super(name, 80); }

        @Override protected int baseDamage() { return 10 + rng.nextInt(7); }

        @Override public void takeDamage(int amount) {          // armor reduces incoming damage
            super.takeDamage(Math.max(1, amount - 3));
        }

        @Override protected void special(Fighter target) {
            System.out.println("  " + getName() + " unleashes POWER SLAM!");
            attack(target, 12);
        }
    }

    static class Mage extends Hero {
        Mage(String name) { super(name, 55); }

        @Override protected int baseDamage() { return 9 + rng.nextInt(6); }
        @Override protected Element element() { return Element.FIRE; }

        @Override protected void special(Fighter target) {
            System.out.println("  " + getName() + " summons a METEOR!");
            attack(target, 14);
        }
    }

    static class Archer extends Hero {
        Archer(String name) { super(name, 65); }

        @Override protected int baseDamage() { return 8 + rng.nextInt(6); }

        @Override protected void special(Fighter target) {
            System.out.println("  " + getName() + " fires a DOUBLE SHOT!");
            attack(target, 4);
            attack(target, 4);
        }
    }

    static abstract class Monster extends Entity {
        protected Monster(String name, int maxHp) { super(name, maxHp); }
        abstract String taunt();
    }

    static class Goblin extends Monster {
        Goblin() { super("Grix", 30); }
        @Override protected int baseDamage() { return 6 + rng.nextInt(5); }
        @Override String taunt() { return "\"Shiny things! Give them!\""; }
    }

    static class Skeleton extends Monster {
        Skeleton() { super("Bonesy", 40); }
        @Override protected int baseDamage() { return 7 + rng.nextInt(6); }
        @Override protected Element element() { return Element.ICE; }
        @Override String taunt() { return "\"Rattle rattle...\""; }
    }

    // [CONCEPT] final class - cannot be extended any further
    static final class Dragon extends Monster {
        Dragon() { super("Ignis", 70); }
        @Override protected int baseDamage() { return 10 + rng.nextInt(7); }
        @Override protected Element element() { return Element.FIRE; }
        @Override String taunt() { return "\"You dare enter my lair?!\""; }
    }

    // [CONCEPT] Nested class that orchestrates the game (association with Hero and Monster)
    static class Battle {
        private final Hero hero;
        private final List<Monster> monsters;
        private final Scanner in;
        private int turn = 0;
        private boolean aborted = false;

        // [CONCEPT] Inner (non-static) class - has access to the enclosing Battle's fields
        class Round {
            void start() {
                turn++;
                System.out.println("\n--- Round " + turn + " ---");
            }
        }
        private final Round round = new Round();

        Battle(Hero hero, List<Monster> monsters, Scanner in) {
            this.hero = hero;
            this.monsters = List.copyOf(monsters);
            this.in = in;
        }

        boolean play() {
            for (Monster m : monsters) {
                System.out.println("\n>>> " + m.getClass().getSimpleName() + " " + m.getName()
                        + " appears! " + m.taunt());

                while (hero.isAlive() && m.isAlive()) {
                    round.start();
                    System.out.println(hero);
                    System.out.println(m);
                    playerTurn(m);
                    if (aborted) return false;
                    if (m.isAlive()) m.attack(hero);   // [CONCEPT] Polymorphism: same call, different behavior
                }

                if (!hero.isAlive()) {
                    System.out.println("\n*** " + hero.getName() + " has fallen. GAME OVER ***");
                    return false;
                }
                System.out.println("\n" + m.getName() + " is defeated!");
                hero.rest();                            // default interface method
            }
            System.out.println("\n*** VICTORY! " + hero.getName() + " conquered the dungeon in "
                    + turn + " rounds! ***");
            return true;
        }

        int getTurns() { return turn; }

        private void playerTurn(Monster target) {
            while (true) {
                System.out.print("[1] Attack  [2] Special  [3] Use item  [4] Guard > ");
                if (!in.hasNextLine()) {
                    aborted = true;
                    System.out.println("\nInput ended. Leaving the dungeon.");
                    return;
                }
                String choice = in.nextLine().trim();
                try {
                    switch (choice) {
                        case "1": hero.attack(target); return;
                        case "2": hero.useSpecial(target); return;
                        case "3": hero.useItem(); return;
                        case "4": hero.guard(); return;
                        default: throw new InvalidActionException("Pick 1, 2, 3 or 4.");
                    }
                } catch (InvalidActionException e) {     // [CONCEPT] Exception handling
                    System.out.println("  ! " + e.getMessage());
                }
            }
        }
    }

    /** Owns the console session and coordinates title, setup, battles, and replay. */
    private static final class GameSession {
        private final Scanner input;

        GameSession(Scanner input) {
            this.input = input;
        }

        void run() {
            if (!showTitleScreen()) {
                System.out.println("Goodbye, adventurer!");
                return;
            }

            boolean playAgain = true;
            while (playAgain) {
                Hero hero = createHero();
                if (hero == null) break;

                List<Monster> monsters = List.of(new Goblin(), new Skeleton(), new Dragon());
                Battle battle = new Battle(hero, monsters, input);
                boolean won = battle.play();
                if (battle.aborted) break;

                showEndScreen(won, hero, battle.getTurns());
                System.out.print("> ");
                String choice = readLine();
                playAgain = choice != null && choice.equalsIgnoreCase("r");
            }
            System.out.println("\nThanks for playing Dungeon Duel!");
        }

        private boolean showTitleScreen() {
            System.out.println();
            System.out.println("==============================================");
            System.out.println("               D U N G E O N   D U E L");
            System.out.println("==============================================");
            System.out.println("  Fight a Goblin, a Skeleton and a Dragon.");
            System.out.println("  Build energy, unleash specials, or guard against attacks!");
            System.out.println("----------------------------------------------");
            System.out.println("   [ENTER] Start game        [Q] Quit");
            System.out.println("==============================================");
            System.out.print("> ");
            String choice = readLine();
            return choice != null && !choice.equalsIgnoreCase("q");
        }

        private Hero createHero() {
            System.out.print("\nName your hero: ");
            String name = readLine();
            if (name == null) return null;
            if (name.isEmpty()) name = "Hero";
            if (name.length() > 20) name = name.substring(0, 20);

            String pick;
            do {
                System.out.print("Choose class - [1] Warrior  [2] Mage  [3] Archer: ");
                pick = readLine();
                if (pick == null) return null;
                if (!pick.matches("[1-3]")) System.out.println("  Choose 1, 2, or 3.");
            } while (!pick.matches("[1-3]"));

            // [CONCEPT] Upcasting: a Hero reference can hold any Hero subclass object
            Hero hero;
            switch (pick) {
                case "2": hero = new Mage(name); break;
                case "3": hero = new Archer(name); break;
                default:  hero = new Warrior(name);
            }

            // [CONCEPT] Anonymous class - a one-off Item implementation defined inline
            hero.getBag().add(new Item() {
                @Override public String label() { return "Mystery Elixir"; }
                @Override public void use(Hero h) { h.heal(15); h.gainEnergy(3); }
            });
            return hero;
        }

        private void showEndScreen(boolean won, Hero hero, int rounds) {
            System.out.println();
            System.out.println("==============================================");
            System.out.println(won ? "                 V I C T O R Y" : "                G A M E   O V E R");
            System.out.println("==============================================");
            System.out.println("  Hero:    " + hero.getName() + " the " + hero.getClass().getSimpleName());
            System.out.println("  Rounds:  " + rounds);
            System.out.println("  Result:  " + (won ? "The dungeon is conquered!" : "The dungeon claimed another soul."));
            System.out.println("  Entities created so far: " + Entity.getCreated());
            System.out.println("----------------------------------------------");
            System.out.println("   [R] Play again            [Q] Quit");
            System.out.println("==============================================");
        }

        private String readLine() {
            return input.hasNextLine() ? input.nextLine().trim() : null;
        }
    }

    public static void main(String[] args) {
        new GameSession(new Scanner(System.in)).run();
    }
}