package com.jeeva.musicstreaming.database.config;

import com.jeeva.musicstreaming.database.routing.DatabaseRole;
import com.jeeva.musicstreaming.database.routing.ReadDataSourceSelectionStrategy;
import com.jeeva.musicstreaming.database.routing.ReadWriteRoutingDataSource;
import com.jeeva.musicstreaming.database.routing.RoundRobinReadDataSourceSelectionStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ReadWriteRoutingDataSourceTest {

    private final TestRoutingDataSource dataSource = new TestRoutingDataSource();

    @AfterEach
    void clearTransactionState() {
        TransactionSynchronizationManager.clear();
    }

    @Test
    void routesNonTransactionalAccessToPrimary() {
        assertThat(dataSource.currentRole()).isEqualTo(DatabaseRole.PRIMARY);
    }

    @Test
    void balancesReadOnlyTransactionsAndPinsTheSelectedDatabase() {
        TransactionSynchronizationManager.initSynchronization();
        TransactionSynchronizationManager.setActualTransactionActive(true);
        TransactionSynchronizationManager.setCurrentTransactionReadOnly(true);

        DatabaseRole firstTransactionRole = dataSource.currentRole();
        assertThat(dataSource.currentRole()).isEqualTo(firstTransactionRole);

        TransactionSynchronizationManager.clear();
        TransactionSynchronizationManager.initSynchronization();
        TransactionSynchronizationManager.setActualTransactionActive(true);
        TransactionSynchronizationManager.setCurrentTransactionReadOnly(true);

        assertThat(dataSource.currentRole()).isNotEqualTo(firstTransactionRole);
    }

    @Test
    void routesWriteTransactionsToPrimary() {
        TransactionSynchronizationManager.setActualTransactionActive(true);
        TransactionSynchronizationManager.setCurrentTransactionReadOnly(false);

        assertThat(dataSource.currentRole()).isEqualTo(DatabaseRole.PRIMARY);
    }

    @Test
    void retriesAReplicaReadConnectionFailureOnPrimary() throws SQLException {
        DataSource primaryDataSource = mock(DataSource.class);
        DataSource replicaDataSource = mock(DataSource.class);
        Connection primaryConnection = mock(Connection.class);
        RecordingReadSelectionStrategy selectionStrategy =
                new RecordingReadSelectionStrategy(DatabaseRole.REPLICA);
        ReadWriteRoutingDataSource routingDataSource = new ReadWriteRoutingDataSource(
                selectionStrategy,
                primaryDataSource,
                replicaDataSource
        );
        routingDataSource.setDefaultTargetDataSource(primaryDataSource);
        routingDataSource.setTargetDataSources(Map.of(
                DatabaseRole.PRIMARY, primaryDataSource,
                DatabaseRole.REPLICA, replicaDataSource
        ));
        routingDataSource.afterPropertiesSet();

        when(replicaDataSource.getConnection()).thenThrow(new SQLException("Replica unavailable"));
        when(primaryDataSource.getConnection()).thenReturn(primaryConnection);
        TransactionSynchronizationManager.initSynchronization();
        TransactionSynchronizationManager.setActualTransactionActive(true);
        TransactionSynchronizationManager.setCurrentTransactionReadOnly(true);

        assertThat(routingDataSource.getConnection()).isSameAs(primaryConnection);
        assertThat(selectionStrategy.failedRole).isEqualTo(DatabaseRole.REPLICA);
        assertThat(selectionStrategy.successfulRole).isEqualTo(DatabaseRole.PRIMARY);
        verify(replicaDataSource).getConnection();
        verify(primaryDataSource).getConnection();
    }

    @Test
    void retriesAPrimaryReadConnectionFailureOnReplica() throws SQLException {
        DataSource primaryDataSource = mock(DataSource.class);
        DataSource replicaDataSource = mock(DataSource.class);
        Connection replicaConnection = mock(Connection.class);
        RecordingReadSelectionStrategy selectionStrategy =
                new RecordingReadSelectionStrategy(DatabaseRole.PRIMARY);
        ReadWriteRoutingDataSource routingDataSource = new ReadWriteRoutingDataSource(
                selectionStrategy,
                primaryDataSource,
                replicaDataSource
        );
        routingDataSource.setDefaultTargetDataSource(primaryDataSource);
        routingDataSource.setTargetDataSources(Map.of(
                DatabaseRole.PRIMARY, primaryDataSource,
                DatabaseRole.REPLICA, replicaDataSource
        ));
        routingDataSource.afterPropertiesSet();

        when(primaryDataSource.getConnection()).thenThrow(new SQLException("Primary unavailable"));
        when(replicaDataSource.getConnection()).thenReturn(replicaConnection);
        TransactionSynchronizationManager.initSynchronization();
        TransactionSynchronizationManager.setActualTransactionActive(true);
        TransactionSynchronizationManager.setCurrentTransactionReadOnly(true);

        assertThat(routingDataSource.getConnection()).isSameAs(replicaConnection);
        assertThat(selectionStrategy.failedRole).isEqualTo(DatabaseRole.PRIMARY);
        assertThat(selectionStrategy.successfulRole).isEqualTo(DatabaseRole.REPLICA);
        verify(primaryDataSource).getConnection();
        verify(replicaDataSource).getConnection();
    }

    @Test
    void doesNotRetryAPrimaryWriteConnectionFailureOnReplica() throws SQLException {
        DataSource primaryDataSource = mock(DataSource.class);
        DataSource replicaDataSource = mock(DataSource.class);
        ReadWriteRoutingDataSource routingDataSource = new ReadWriteRoutingDataSource(
                new RecordingReadSelectionStrategy(DatabaseRole.PRIMARY),
                primaryDataSource,
                replicaDataSource
        );
        routingDataSource.setDefaultTargetDataSource(primaryDataSource);
        routingDataSource.setTargetDataSources(Map.of(
                DatabaseRole.PRIMARY, primaryDataSource,
                DatabaseRole.REPLICA, replicaDataSource
        ));
        routingDataSource.afterPropertiesSet();

        when(primaryDataSource.getConnection()).thenThrow(new SQLException("Primary unavailable"));
        TransactionSynchronizationManager.initSynchronization();
        TransactionSynchronizationManager.setActualTransactionActive(true);
        TransactionSynchronizationManager.setCurrentTransactionReadOnly(false);

        assertThatThrownBy(routingDataSource::getConnection)
                .isInstanceOf(SQLException.class);
        verify(primaryDataSource).getConnection();
        verifyNoInteractions(replicaDataSource);
    }

    private static class TestRoutingDataSource extends ReadWriteRoutingDataSource {
        TestRoutingDataSource() {
            super(
                    new RoundRobinReadDataSourceSelectionStrategy(),
                    new DriverManagerDataSource(),
                    new DriverManagerDataSource()
            );
        }

        Object currentRole() {
            return determineCurrentLookupKey();
        }
    }

    private static class RecordingReadSelectionStrategy
            implements ReadDataSourceSelectionStrategy {

        private final DatabaseRole selectedRole;
        private DatabaseRole successfulRole;
        private DatabaseRole failedRole;

        private RecordingReadSelectionStrategy(DatabaseRole selectedRole) {
            this.selectedRole = selectedRole;
        }

        @Override
        public DatabaseRole select() {
            return selectedRole;
        }

        @Override
        public void recordConnectionSuccess(DatabaseRole role) {
            successfulRole = role;
        }

        @Override
        public void recordConnectionFailure(DatabaseRole role) {
            failedRole = role;
        }
    }
}
