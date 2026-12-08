/** Lightweight regression checks for the game rules; run with {@code java DungeonGameTests}. */
public final class DungeonGameTests {
    private static int checks;

    private DungeonGameTests() { }

    public static void main(String[] args) throws Exception {
        warriorArmorReducesDamage();
        guardReducesOnlyTheNextHit();
        energyIsBoundedAndSpecialSpendsItsCost();
        insufficientEnergyDoesNotUseSpecial();
        healingCannotExceedMaximumHealth();
        defeatedEntitiesCannotRecoverFromDamage();
        emptyInventoryReportsAnInvalidAction();
        System.out.println("Passed " + checks + " dungeon game checks.");
    }

    private static void warriorArmorReducesDamage() {
        DungeonGame.Warrior hero = new DungeonGame.Warrior("Test");
        hero.takeDamage(10);
        assertEquals(73, hero.getHp(), "Warrior armor reduces incoming damage by 3");
    }

    private static void guardReducesOnlyTheNextHit() {
        DungeonGame.Archer hero = new DungeonGame.Archer("Test");
        hero.guard();
        hero.takeDamage(10);
        assertEquals(60, hero.getHp(), "Guard halves the next hit, rounding up");
        hero.takeDamage(10);
        assertEquals(50, hero.getHp(), "Guard expires after one hit");
    }

    private static void energyIsBoundedAndSpecialSpendsItsCost() throws Exception {
        DungeonGame.Mage hero = new DungeonGame.Mage("Test");
        DungeonGame.Goblin target = new DungeonGame.Goblin();
        hero.gainEnergy(100);
        assertEquals(DungeonGame.Hero.MAX_ENERGY, hero.getEnergy(), "Energy is capped");
        hero.useSpecial(target);
        assertEquals(DungeonGame.Hero.MAX_ENERGY - DungeonGame.Hero.SPECIAL_COST,
                hero.getEnergy(), "A special spends energy without refunding attack energy");
        assertTrue(target.getHp() < target.getMaxHp(), "Special attacks damage their target");
    }

    private static void insufficientEnergyDoesNotUseSpecial() {
        DungeonGame.Warrior hero = new DungeonGame.Warrior("Test");
        try {
            hero.useSpecial(new DungeonGame.Goblin());
            throw new AssertionError("Expected an insufficient-energy error");
        } catch (DungeonGame.InvalidActionException expected) {
            assertEquals(0, hero.getEnergy(), "Rejected special leaves energy unchanged");
        }
    }

    private static void healingCannotExceedMaximumHealth() {
        DungeonGame.Archer hero = new DungeonGame.Archer("Test");
        hero.takeDamage(10);
        hero.heal(100);
        assertEquals(hero.getMaxHp(), hero.getHp(), "Healing is clamped to maximum health");
    }

    private static void defeatedEntitiesCannotRecoverFromDamage() {
        DungeonGame.Goblin monster = new DungeonGame.Goblin();
        monster.takeDamage(1000);
        monster.takeDamage(-100);
        assertEquals(0, monster.getHp(), "Further damage cannot change defeated health");
        assertTrue(!monster.isAlive(), "An entity at zero health is defeated");
    }

    private static void emptyInventoryReportsAnInvalidAction() {
        DungeonGame.Inventory<DungeonGame.Item> inventory = new DungeonGame.Inventory<>();
        try {
            inventory.take();
            throw new AssertionError("Expected an empty-inventory error");
        } catch (DungeonGame.InvalidActionException expected) {
            assertTrue(expected.getMessage().contains("empty"), "Empty inventory explains the problem");
        }
    }

    private static void assertEquals(int expected, int actual, String message) {
        checks++;
        if (expected != actual) {
            throw new AssertionError(message + ": expected " + expected + ", got " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
}
