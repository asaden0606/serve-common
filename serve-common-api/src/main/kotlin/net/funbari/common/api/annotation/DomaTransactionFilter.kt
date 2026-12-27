package net.funbari.common.api.annotation

import jakarta.annotation.Priority
import jakarta.inject.Inject
import jakarta.ws.rs.Priorities
import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerRequestFilter
import jakarta.ws.rs.container.ContainerResponseContext
import jakarta.ws.rs.container.ContainerResponseFilter
import jakarta.ws.rs.ext.Provider
import org.seasar.doma.jdbc.Config
import org.seasar.doma.jdbc.tx.LocalTransaction
import org.seasar.doma.jdbc.tx.LocalTransactionDataSource
import java.io.IOException

@Provider
@Transactional
@Priority(Priorities.AUTHENTICATION - 100)
open class DomaTransactionFilter : ContainerRequestFilter, ContainerResponseFilter {

    private val domaConfig: Config?

    protected constructor() {
        this.domaConfig = null
    }

    @Inject
    constructor(domaConfig: Config) {
        this.domaConfig = domaConfig
    }

    protected open fun getDomaConfig(): Config {
        return domaConfig
            ?: throw IllegalStateException("Doma Config must be injected or getDomaConfig() must be overridden")
    }

    private fun getLocalTransaction(): LocalTransaction {
        val config = getDomaConfig()
        val dataSource = config.dataSource
        if (dataSource is LocalTransactionDataSource) {
            return dataSource.getLocalTransaction(config.jdbcLogger)
        }
        throw IllegalStateException("DataSource must be an instance of LocalTransactionDataSource")
    }

    @Throws(IOException::class)
    override fun filter(requestContext: ContainerRequestContext) {
        getLocalTransaction().begin()
    }

    @Throws(IOException::class)
    override fun filter(
        requestContext: ContainerRequestContext,
        responseContext: ContainerResponseContext
    ) {
        val tx = getLocalTransaction()

        if (tx.isActive) {
            try {
                if (responseContext.status >= 400) {
                    tx.rollback()
                } else {
                    tx.commit()
                }
            } catch (e: Exception) {
                tx.rollback()
                throw RuntimeException(e)
            }
        }
    }
}
