package com.intermodular.vulnfollowup.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Pool de hilos para las importaciones (tarea pesada en segundo plano).
// Tamaño FIJO (2): si llegan muchas importaciones a la vez, esperan en la cola en vez de crear
// hilos sin límite y agotar la memoria (newCachedThreadPool sería vulnerable a una denegación de servicio).
// destroyMethod = "shutdown": al parar la aplicación no acepta más trabajos y deja terminar los que hay.
@Configuration
public class ImportExecutorConfig {

    public static final int IMPORT_THREADS = 2;

    @Bean(destroyMethod = "shutdown")
    public ExecutorService importExecutor() {
        AtomicInteger counter = new AtomicInteger(); // nombres únicos aunque se creen hilos a la vez
        ThreadFactory namedThreads = task -> {
            Thread thread = new Thread(task, "import-worker-" + counter.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        };
        return Executors.newFixedThreadPool(IMPORT_THREADS, namedThreads);
    }
}
