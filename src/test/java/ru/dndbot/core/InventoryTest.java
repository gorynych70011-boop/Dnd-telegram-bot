package ru.dndbot.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

public class InventoryTest {
    private Inventory inventory;

    @BeforeEach
    void setUp(){
        inventory = new Inventory();
    }

    @Test
    void newInventory_isEmpty(){
        assertTrue(inventory.isEmpty());
    }

    @Test
    void addItems_increasesSize(){
        Item sword = new Item("Меч", "Обычный", 5, 0, 0, 0, true, EquipmentSlot.MAIN_HAND);
        inventory.addItem(sword);

        assertFalse(inventory.isEmpty());
    }

    @Test
    void removeItem_decreasesSize(){
        Item sword = new Item("Меч", "Обычный", 5, 0, 0, 0, true, EquipmentSlot.MAIN_HAND);
        inventory.addItem(sword);

        inventory.removeItem("Меч");
        assertTrue(inventory.isEmpty());
    }

    @Test
    void addAndRemoveSpecificItem_sword(){
        Item sword = new Item("Меч", "Обычный", 5, 0, 0, 0, true, EquipmentSlot.MAIN_HAND);

        inventory.addItem(sword);

        assertFalse(inventory.isEmpty());

        Item stored = inventory.getItems().iterator().next();
        assertSame(sword, stored);
        assertEquals("Меч", stored.getName());
        assertEquals("Обычный", stored.getRarity());
        assertEquals(5, stored.getBonusStr());
        assertEquals(0, stored.getBonusArmor());
        assertEquals(EquipmentSlot.MAIN_HAND, stored.getSlot());

        inventory.removeItem("Меч");

        assertTrue(inventory.isEmpty());

    }
}
