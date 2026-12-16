package com.project.input;

import com.project.model.Bus;

public final class Validator {

    private Validator() {
    }

    public static boolean isValidNumber(String number) {
        return isValidTextField(number);
    }

    public static boolean isValidModel(String model) {
        return isValidTextField(model);
    }

    public static boolean isValidMileage(int mileage) {
        return mileage >= Bus.MIN_MILEAGE && mileage <= Bus.MAX_MILEAGE;
    }

    public static boolean isValidBus(String number, String model, int mileage) {
        return isValidNumber(number)
                && isValidModel(model)
                && isValidMileage(mileage);
    }

    public static boolean isValidBus(Bus bus) {
        return bus != null && isValidBus(bus.getNumber(), bus.getModel(), bus.getMileage());
    }

    private static boolean isValidTextField(String value) {
        return value != null
                && !value.isBlank()
                && value.indexOf(';') < 0
                && value.indexOf('\n') < 0
                && value.indexOf('\r') < 0;
    }
}