package com.project.input;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import com.project.model.Bus;

import java.util.Objects;
import java.util.Random;
import java.util.stream.Stream;

public final class RandomBusDataFiller implements DataFiller<Bus> {
    private static final String PLATE_LETTERS = "АВЕКМНОРСТУХ";
    private static final String[] MODELS = {
            "ЛиАЗ-5292",
            "МАЗ-203",
            "ПАЗ-3205",
            "НефАЗ-5299",
            "Волгабас-5270",
            "КАМАЗ-6282",
            "Yutong ZK6122",
            "ГАЗель City"
    };
    private static final int MAX_GENERATED_MILEAGE = 500_000;

    private final Random random;

    public RandomBusDataFiller() {
        this(new Random());
    }

    public RandomBusDataFiller(Random random) {
        this.random = Objects.requireNonNull(random, "Генератор Random не может быть null");
    }

    @Override
    public CustomList<Bus> fill(int size) {
        if (size < 0) {
            throw new IllegalArgumentException(
                    "Количество автобусов не может быть отрицательным: " + size);
        }
        if (size == 0) {
            return new CustomArrayList<>();
        }

        return Stream.generate(this::generateBus)
                .limit(size)
                .collect(CustomArrayList.toCustomList());
    }

    private Bus generateBus() {
        String number = generateNumber();
        String model = MODELS[random.nextInt(MODELS.length)];
        int mileage = random.nextInt(MAX_GENERATED_MILEAGE + 1);

        return Bus.builder()
                .number(number)
                .model(model)
                .mileage(mileage)
                .build();
    }

    private String generateNumber() {
        char first = PLATE_LETTERS.charAt(random.nextInt(PLATE_LETTERS.length()));
        int digits = random.nextInt(1000);
        char second = PLATE_LETTERS.charAt(random.nextInt(PLATE_LETTERS.length()));
        char third = PLATE_LETTERS.charAt(random.nextInt(PLATE_LETTERS.length()));

        return new StringBuilder(6)
                .append(first)
                .append(digits < 10 ? "00" : (digits < 100 ? "0" : ""))
                .append(digits)
                .append(second)
                .append(third)
                .toString();
    }
}