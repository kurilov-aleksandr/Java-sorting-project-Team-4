package com.project.model;

import java.util.Objects;

public final class Bus {
    public static final int MIN_MILEAGE = 0;
    public static final int MAX_MILEAGE = 2_000_000;

    private final String number;
    private final String model;
    private final int mileage;

    private Bus(Builder builder) {
        this.number = builder.number;
        this.model = builder.model;
        this.mileage = builder.mileage;
    }

    public String getNumber() {
        return number;
    }

    public String getModel() {
        return model;
    }

    public int getMileage() {
        return mileage;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Bus bus = (Bus) o;
        return mileage == bus.mileage
                && Objects.equals(number, bus.number)
                && Objects.equals(model, bus.model);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, model, mileage);
    }

    @Override
    public String toString() {
        return "Bus{"
                + "number='" + number + '\''
                + ", model='" + model + '\''
                + ", mileage=" + mileage
                + '}';
    }

    public static class Builder {
        private String number;
        private String model;
        private int mileage;

        public Builder number(String number) {
            this.number = number;
            return this;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder mileage(int mileage) {
            this.mileage = mileage;
            return this;
        }

        public Bus build() {
            if (number == null || number.isBlank()) {
                throw new IllegalArgumentException("Номер автобуса не может быть пустым");
            }
            if (model == null || model.isBlank()) {
                throw new IllegalArgumentException("Модель автобуса не может быть пустой");
            }
            if (mileage < MIN_MILEAGE || mileage > MAX_MILEAGE) {
                throw new IllegalArgumentException(
                        "Пробег должен быть в диапазоне от " + MIN_MILEAGE + " до " + MAX_MILEAGE);
            }
            this.number = this.number.trim();
            this.model = this.model.trim();
            return new Bus(this);
        }
    }
}