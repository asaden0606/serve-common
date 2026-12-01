package net.funbari.common.auth.model;

public record ResetPasswordRequest(String key, String password) {}
