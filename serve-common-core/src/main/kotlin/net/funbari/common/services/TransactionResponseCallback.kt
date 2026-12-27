package net.funbari.common.services

fun interface TransactionResponseCallback<T> {
    fun execute(): T
}
