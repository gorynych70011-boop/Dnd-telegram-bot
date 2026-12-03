package ru.dndbot.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EquipmentTest {
    private Equipment equipment;

    @BeforeEach
    void setUp(){
        equipment = new Equipment();
        Character character = new Character("Test", "Hero", "Fighter", "Human", "Tester",
                10, 10, 10, 10, 10, 10, 100, 10);
    }


    @Test
    void newEquipment_hasNoItemsInAnySlot(){
        for(EquipmentSlot slot : EquipmentSlot.values()){
            assertNull(equipment.getItem(slot), "Слот" + slot + "должен быть пустым");
        }
    }

    @Test
    void newEquipment_hasZeroTotalArmorAndAttack(){
        assertEquals(0, equipment.getTotalArmor());
        assertEquals(0, equipment.getTotalAttack());
    }


    @Test
    void newEquipment_putsItemIntoCorrectSlot(){
        Item sword = new Item("Меч", "Обычный", 5, 0, 0, 0, true, EquipmentSlot.MAIN_HAND);
        equipment.equip(sword);
        assertSame(sword, equipment.getItem(EquipmentSlot.MAIN_HAND));
    }

    @Test
    void newEquipment_replaceExistingItemInSameSlot() {
        Item first = new Item("Меч", "Обычный", 5, 0, 0, 0, true, EquipmentSlot.MAIN_HAND);
        Item second = new Item("Топор", "Необычный", 10, 0, 0, 0, true, EquipmentSlot.MAIN_HAND);

        equipment.equip(first);
        equipment.equip(second);

        assertSame(second, equipment.getItem(EquipmentSlot.MAIN_HAND));
    }

    @Test
    void equip_nonEquipptableItem_doesNothingOrThrows(){
        Item potion = new Item("Зелье лечения", "Необычный", 0, 0, 20, true);
        assertDoesNotThrow(() -> equipment.equip(potion));
        assertNull(equipment.getItem(EquipmentSlot.MAIN_HAND));
    }

    @Test
    void unequip_removesItemAndReturnsIt(){
        Item sword = new Item("Меч", "Обычный", 5, 0, 0, 0, true, EquipmentSlot.MAIN_HAND);
        equipment.equip(sword);

        Item removed = equipment.unequip(EquipmentSlot.MAIN_HAND);

        assertSame(sword, removed);
        assertNull(equipment.unequip(EquipmentSlot.MAIN_HAND));
    }
}
