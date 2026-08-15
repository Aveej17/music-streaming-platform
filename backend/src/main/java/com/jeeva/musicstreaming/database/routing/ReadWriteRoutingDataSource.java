package com.jeeva.musicstreaming.database.routing;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Routes writes to the primary. It delegates read-target selection and pins
 * the result to the current read-only transaction.
 */
@Slf4j
public class ReadWriteRoutingDataSource extends AbstractRoutingDataSource {

    private final ReadDataSourceSelectionStrategy readSelectionStrategy;
    private final DataSource primaryDataSource;
    private final DataSource replicaDataSource;

    public ReadWriteRoutingDataSource(
            ReadDataSourceSelectionStrategy readSelectionStrategy,
            DataSource primaryDataSource,
            DataSource replicaDataSource) {
        this.readSelectionStrategy = readSelectionStrategy;
        this.primaryDataSource = primaryDataSource;
        this.replicaDataSource = replicaDataSource;
    }

    @Override
    protected Object determineCurrentLookupKey() {
        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isCurrentTransactionReadOnly()) {
            return currentOrNewReadRole();
        }

        log.debug("Routing write or non-transactional database access to PRIMARY.");
        return DatabaseRole.PRIMARY;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return getConnectionWithReadFallback(
                super::getConnection,
                primaryDataSource::getConnection,
                replicaDataSource::getConnection
        );
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return getConnectionWithReadFallback(
                () -> super.getConnection(username, password),
                () -> primaryDataSource.getConnection(username, password),
                () -> replicaDataSource.getConnection(username, password)
        );
    }

    private DatabaseRole currentOrNewReadRole() {
        Object currentRole = TransactionSynchronizationManager.getResource(this);
        if (currentRole instanceof DatabaseRole role) {
            log.debug("Reusing pinned read database role. role={}", role);
            return role;
        }

        DatabaseRole selectedRole = readSelectionStrategy.select();
        log.debug(
                "Selected database role for new read-only transaction. role={}, strategy={}",
                selectedRole,
                readSelectionStrategy.getClass().getSimpleName()
        );

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.bindResource(this, selectedRole);
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCompletion(int status) {
                            TransactionSynchronizationManager.unbindResourceIfPossible(
                                    ReadWriteRoutingDataSource.this);
                        }
                    }
            );
        }
        return selectedRole;
    }

    private Connection getConnectionWithReadFallback(
            ConnectionSupplier selectedDataSourceConnection,
            ConnectionSupplier primaryConnection,
            ConnectionSupplier replicaConnection) throws SQLException {
        DatabaseRole selectedRole = (DatabaseRole) determineCurrentLookupKey();
        try {
            Connection connection = selectedDataSourceConnection.get();
            readSelectionStrategy.recordConnectionSuccess(selectedRole);
            return connection;
        } catch (SQLException selectedDataSourceFailure) {
            readSelectionStrategy.recordConnectionFailure(selectedRole);
            if (!isReadOnlyTransaction()) {
                log.warn("Database connection acquisition failed. role={}", selectedRole);
                throw selectedDataSourceFailure;
            }

            DatabaseRole fallbackRole = selectedRole == DatabaseRole.PRIMARY
                    ? DatabaseRole.REPLICA
                    : DatabaseRole.PRIMARY;
            ConnectionSupplier fallbackConnection = fallbackRole == DatabaseRole.PRIMARY
                    ? primaryConnection
                    : replicaConnection;

            log.warn(
                    "Read database connection acquisition failed; retrying on fallback role. "
                            + "failedRole={}, fallbackRole={}",
                    selectedRole,
                    fallbackRole
            );
            pinReadRole(fallbackRole);
            try {
                Connection connection = fallbackConnection.get();
                readSelectionStrategy.recordConnectionSuccess(fallbackRole);
                return connection;
            } catch (SQLException fallbackFailure) {
                fallbackFailure.addSuppressed(selectedDataSourceFailure);
                log.error("Read fallback connection acquisition also failed.", fallbackFailure);
                throw fallbackFailure;
            }
        }
    }

    private boolean isReadOnlyTransaction() {
        return TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isCurrentTransactionReadOnly();
    }

    private void pinReadRole(DatabaseRole role) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.unbindResourceIfPossible(this);
            TransactionSynchronizationManager.bindResource(this, role);
        }
    }

    @FunctionalInterface
    private interface ConnectionSupplier {
        Connection get() throws SQLException;
    }
}
