package dev.silverandro.awl.external.vineflower;

import dev.silverandro.awl.Constants;
import dev.silverandro.awl.Context;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.jar.JarFile;

public final class VineflowerManager {
    public sealed interface Task<T> permits Task.Decompile, Task.EnsureVineflower {
        record Decompile(String className) implements Task<String> {}
        record EnsureVineflower() implements Task<Void> {}
    }

    private static final Path VINEFLOWER_JAR = Path.of("awl_external_libs", "vineflower.jar");

    private record Job<T>(Task<T> task, CompletableFuture<T> future) {}

    private static final BlockingQueue<Job<?>> jobs = new LinkedBlockingQueue<>();

    private static final VineflowerInstaller installer = new VineflowerInstaller(VINEFLOWER_JAR);
    private static final VineflowerDecompiler decompiler = new VineflowerDecompiler(VINEFLOWER_JAR);

    static {
        Thread worker = new Thread(VineflowerManager::drain, "awl-external-worker");
        worker.setDaemon(true);
        worker.start();
    }

    private VineflowerManager() {}

    public static <T> CompletableFuture<T> submit(Task<T> task) {
        CompletableFuture<T> future = new CompletableFuture<>();
        jobs.add(new Job<>(task, future));
        return future;
    }

    private static void drain() {
        while (true) {
            try {
                Job<?> job = jobs.take();
                handle(job.task(), job.future());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (RuntimeException e) {
                Constants.LOG.error("External task worker failed", e);
            }
        }
    }

    private static void handle(Task<?> task, CompletableFuture<?> future) {
        try {
            switch (task) {
                case Task.Decompile decompile -> decompiler.decompile(decompile.className());
                case Task.EnsureVineflower ignored -> {
                    installer.install();
                    loadOntoClasspath();
                }
            }
            future.complete(null);
        } catch (Exception e) {
            Constants.LOG.error("Vineflower task {} failed", task, e);
            future.completeExceptionally(e);
        }
    }

    private static void loadOntoClasspath() {
        try {
            JarFile jar = new JarFile(VINEFLOWER_JAR.toFile());
            Context.instrumentation().appendToSystemClassLoaderSearch(jar);
            Constants.LOG.info("Added {} to the system class loader search path", VINEFLOWER_JAR);
        } catch (IOException e) {
            throw new RuntimeException("Failed to open Vineflower jar " + VINEFLOWER_JAR, e);
        }
    }
}
