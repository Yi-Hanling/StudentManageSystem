package org.example.day19;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadPoolTest {

    public static void main(String[] args) {

        ExecutorService pool =
                Executors.newFixedThreadPool(3);

        for (int i = 1; i <= 10; i++) {

            int taskId = i;

            pool.execute(() -> {
                System.out.println(
                        "任务" + taskId +
                                "由线程" +
                                Thread.currentThread().getName() +
                                "执行"
                );
            });
        }

        pool.shutdown();
    }
}