package com.rpg.concurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class ConcurrentAttempts {

    private ConcurrentAttempts() {}

    public static List<Throwable> runAtOnce(Runnable... attempts) throws InterruptedException {
        CountDownLatch startSignal = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(attempts.length);
        try {
            List<Future<Throwable>> pendingOutcomes = new ArrayList<>();
            for (Runnable attempt : attempts) {
                pendingOutcomes.add(executor.submit(() -> {
                    startSignal.await();
                    return refusalOf(attempt);
                }));
            }
            startSignal.countDown();
            List<Throwable> outcomes = new ArrayList<>();
            for (Future<Throwable> pendingOutcome : pendingOutcomes) {
                outcomes.add(pendingOutcome.get());
            }
            return outcomes;
        } catch (ExecutionException e) {
            throw new AssertionError(e.getCause());
        } finally {
            executor.shutdownNow();
        }
    }

    private static Throwable refusalOf(Runnable attempt) {
        try {
            attempt.run();
            return null;
        } catch (RuntimeException refusal) {
            return refusal;
        }
    }
}
