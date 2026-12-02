package net.funbari.common.api.annotation;

import java.io.IOException;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

import org.seasar.doma.jdbc.Config;
import org.seasar.doma.jdbc.tx.LocalTransaction;
import org.seasar.doma.jdbc.tx.LocalTransactionDataSource;

@Provider
@Transactional
@Priority(Priorities.AUTHENTICATION - 100)
public class DomaTransactionFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private final Config domaConfig;

    protected DomaTransactionFilter() {
        this.domaConfig = null;
    }

    @Inject
    public DomaTransactionFilter(Config domaConfig) {
        this.domaConfig = domaConfig;
    }

    protected Config getDomaConfig() {
        if (domaConfig == null) {
            throw new IllegalStateException("Doma Config must be injected or getDomaConfig() must be overridden");
        }
        return domaConfig;
    }

    private LocalTransaction getLocalTransaction() {
        Config config = getDomaConfig();
        if (config.getDataSource() instanceof LocalTransactionDataSource ltds) {
            return ltds.getLocalTransaction(config.getJdbcLogger());
        }
        throw new IllegalStateException("DataSource must be an instance of LocalTransactionDataSource");
    }

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        getLocalTransaction().begin();
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        LocalTransaction tx = getLocalTransaction();

        if (tx.isActive()) {
            try {
                if (responseContext.getStatus() >= 400) {
                    tx.rollback();
                } else {
                    tx.commit();
                }
            } catch (Exception e) {
                tx.rollback();
                throw new RuntimeException(e);
            }
        }
    }
}
