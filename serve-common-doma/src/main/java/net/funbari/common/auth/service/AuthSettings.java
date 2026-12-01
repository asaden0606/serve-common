package net.funbari.common.auth.service;

import java.util.Objects;
import java.util.function.Supplier;

public class AuthSettings {
    private final Supplier<String> saltSupplier;
    private final String pepper;
    private final byte[] tokenSecretBytes;
    private final String autoLoginPath;

    public AuthSettings(
            Supplier<String> saltSupplier,
            String pepper,
            byte[] tokenSecretBytes,
            String autoLoginPath) {
        this.saltSupplier = Objects.requireNonNull(saltSupplier, "saltSupplier must not be null");
        this.pepper = pepper != null ? pepper : "";
        this.tokenSecretBytes = Objects.requireNonNull(tokenSecretBytes, "tokenSecretBytes must not be null");
        this.autoLoginPath = autoLoginPath != null ? autoLoginPath : "/auth/auto_login";
    }

    public String getSalt() {
        return saltSupplier.get();
    }

    public String getPepper() {
        return pepper;
    }

    public byte[] getTokenSecretBytes() {
        return tokenSecretBytes;
    }

    public String getAutoLoginPath() {
        return autoLoginPath;
    }
}
