package com.project.model;

import java.util.Comparator;

public final class BusComparators {

        public static final Comparator<Bus> BY_NUMBER = Comparator.comparing(Bus::getNumber,
                        String.CASE_INSENSITIVE_ORDER);

        public static final Comparator<Bus> BY_MODEL = Comparator.comparing(Bus::getModel,
                        String.CASE_INSENSITIVE_ORDER);

        public static final Comparator<Bus> BY_MILEAGE = Comparator.comparingInt(Bus::getMileage);

        public static final Comparator<Bus> BY_ALL_FIELDS = BY_NUMBER.thenComparing(BY_MODEL).thenComparing(BY_MILEAGE);

        private BusComparators() {
        }
}