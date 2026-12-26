package dev.silverandro.awl.external.vineflower;

import dev.silverandro.awl.Constants;

import java.nio.file.Path;

final class VineflowerDecompiler {
    private final Path vineflowerJar;

    VineflowerDecompiler(Path vineflowerJar) {
        this.vineflowerJar = vineflowerJar;
    }

    void decompile(String className) {
        Constants.LOG.info("Decompiling {} with {}", className, vineflowerJar);
        // TODO: actually invoke Vineflower on the class file.
    }
}
