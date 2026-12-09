package dev.silverandro.awl;

import dev.silverandro.awl.external.vineflower.VFDownloader;
import dev.silverandro.awl.patching.ClassPatcher;
import dev.silverandro.awl.platform.Services;

import java.io.IOException;
import java.lang.instrument.Instrumentation;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;

public class AwlCommon {
    public static void init(Instrumentation instrumentation) {
        Constants.LOG.info("Detected platform is {}.", Services.PLATFORM.getPlatformName());
        Constants.LOG.info("Instrumentation object: {}", instrumentation.toString());
        ClassPatcher.setInstrumentationObject(instrumentation);

        try {
            VFDownloader.downloadVineflower();
        } catch (IOException | SignatureException | InvalidKeyException | InvalidKeySpecException |
                 NoSuchAlgorithmException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
