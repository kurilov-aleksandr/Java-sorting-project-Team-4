package com.project.input;

import com.project.model.Bus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorTest {

    @Test
    void shouldAcceptValidBusAndBoundaryMileageValues() {
        assertTrue(Validator.isValidBus("А123ВС", "ЛиАЗ-5292", Bus.MIN_MILEAGE));
        assertTrue(Validator.isValidBus("B456DE", "ПАЗ", 150_000));
        assertTrue(Validator.isValidBus("42А", "МАЗ-203", Bus.MAX_MILEAGE));

        Bus bus = Bus.builder()
                .number("А123ВС")
                .model("ЛиАЗ-5292")
                .mileage(50_000)
                .build();
        assertTrue(Validator.isValidBus(bus));
    }

    @Test
    void shouldRejectNullOrBlankNumberAndModel() {
        assertFalse(Validator.isValidNumber(null));
        assertFalse(Validator.isValidNumber(""));
        assertFalse(Validator.isValidNumber("   "));

        assertFalse(Validator.isValidModel(null));
        assertFalse(Validator.isValidModel(""));
        assertFalse(Validator.isValidModel("\t "));

        assertFalse(Validator.isValidBus(null, "ЛиАЗ", 100));
        assertFalse(Validator.isValidBus("   ", "ЛиАЗ", 100));
        assertFalse(Validator.isValidBus("А123ВС", null, 100));
        assertFalse(Validator.isValidBus("А123ВС", "", 100));
        assertFalse(Validator.isValidBus(null));
    }

    @Test
    void shouldRejectCsvDelimitersAndLineBreaks() {
        assertFalse(Validator.isValidNumber("А123;ВС"));
        assertFalse(Validator.isValidModel("ПАЗ;3205"));
        assertFalse(Validator.isValidNumber("А123\nВС"));
        assertFalse(Validator.isValidModel("ЛиАЗ\r5292"));

        assertFalse(Validator.isValidBus("А123;ВС", "ЛиАЗ", 100));
        assertFalse(Validator.isValidBus("А123ВС", "ПАЗ;3205", 100));
    }

    @Test
    void shouldRejectOutOfRangeMileage() {
        assertFalse(Validator.isValidMileage(-1));
        assertFalse(Validator.isValidMileage(Integer.MIN_VALUE));
        assertFalse(Validator.isValidMileage(Bus.MAX_MILEAGE + 1));
        assertFalse(Validator.isValidMileage(Integer.MAX_VALUE));

        assertFalse(Validator.isValidBus("А123ВС", "ЛиАЗ", -1));
        assertFalse(Validator.isValidBus("А123ВС", "ЛиАЗ", Bus.MAX_MILEAGE + 1));
    }
}