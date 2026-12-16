package com.project.input;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import com.project.model.Bus;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomBusDataFillerTest {

    @Test
    void shouldGenerateRequestedNumberOfValidBusesViaStreamApi() {
        DataFiller<Bus> filler = new RandomBusDataFiller(new Random(42L));

        CustomList<Bus> buses = filler.fill(200);

        assertInstanceOf(CustomArrayList.class, buses);
        assertEquals(200, buses.size());

        boolean hasEvenMileage = false;
        boolean hasOddMileage = false;

        for (Bus bus : buses) {
            assertNotNull(bus);
            assertTrue(Validator.isValidBus(bus));
            if (bus.getMileage() % 2 == 0) {
                hasEvenMileage = true;
            } else {
                hasOddMileage = true;
            }
        }

        assertTrue(hasEvenMileage);
        assertTrue(hasOddMileage);
    }

    @Test
    void shouldBeDeterministicWithSameSeed() {
        CustomList<Bus> first = new RandomBusDataFiller(new Random(123L)).fill(15);
        CustomList<Bus> second = new RandomBusDataFiller(new Random(123L)).fill(15);

        assertEquals(first, second);
    }

    @Test
    void shouldReturnEmptyListForZeroSize() {
        CustomList<Bus> empty = new RandomBusDataFiller().fill(0);

        assertTrue(empty.isEmpty());
        assertEquals(0, empty.size());
    }

    @Test
    void shouldRejectNegativeSizeAndNullRandom() {
        RandomBusDataFiller filler = new RandomBusDataFiller();

        assertThrows(IllegalArgumentException.class, () -> filler.fill(-1));
        assertThrows(NullPointerException.class, () -> new RandomBusDataFiller(null));
    }
}