package net.funbari.common.services;

@FunctionalInterface
public interface TransactionResponseCallback<T> {
    T execute();
}
