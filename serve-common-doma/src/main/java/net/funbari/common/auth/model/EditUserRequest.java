package net.funbari.common.auth.model;

public record EditUserRequest(int userId, String userName, String email, boolean isAdmin) {}
