package com.project.concurrency;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;

import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

public final class ParallelOccurrenceCounter<T>
        implements OccurrenceCounter<T> {

    private final int threadCount;

    public ParallelOccurrenceCounter() {
        this(Runtime.getRuntime().availableProcessors());
    }

    public ParallelOccurrenceCounter(int threadCount) {
        if (threadCount <= 0) {
            throw new IllegalArgumentException(
                    "Количество потоков должно быть положительным");
        }

        this.threadCount = threadCount;
    }


    @Override
    public int countOccurrences(CustomList<T> list, T target) {
        Objects.requireNonNull(list, "Коллекция не задана");

        if (Thread.currentThread().isInterrupted()) {
            throw new IllegalStateException("Подсчёт прерван");
        }

        int size = list.size();

        if (size == 0) {
            return 0;
        }

        int taskCount = Math.min(threadCount, size);
        ExecutorService executor =
                Executors.newFixedThreadPool(taskCount);

        try {
            CustomList<Future<Integer>> futures =
                    IntStream.range(0, taskCount)
                            .mapToObj(taskIndex -> {
                                int from = (int) (
                                        (long) taskIndex * size / taskCount);
                                int to = (int) (
                                        (long) (taskIndex + 1)
                                                * size / taskCount);

                                return executor.submit(
                                        () -> countRange(
                                                list, target, from, to));
                            })
                            .collect(CustomArrayList.toCustomList());

            int total = 0;

            for (Future<Integer> future : futures) {
                total += future.get();
            }

            return total;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Подсчёт прерван", e);

        } catch (ExecutionException e) {
            throw new IllegalStateException(
                    "Ошибка при подсчёте вхождений", e.getCause());

        } finally {
            executor.shutdownNow();
        }
    }

    public int countAndPrint(CustomList<T> list, T target) {
        int result = countOccurrences(list, target);
        System.out.println("Количество вхождений: " + result);
        return result;
    }

    private int countRange(
            CustomList<T> list,
            T target,
            int from,
            int to) {

        int count = 0;

        for (int i = from; i < to; i++) {
            if (Thread.currentThread().isInterrupted()) {
                throw new CancellationException("Задача прервана");
            }

            if (Objects.equals(target, list.get(i))) {
                count++;
            }
        }

        return count;
    }
}