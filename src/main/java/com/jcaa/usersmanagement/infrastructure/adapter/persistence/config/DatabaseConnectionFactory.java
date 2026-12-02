package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DatabaseConnectionFactory {

  public Connection createConnection(final DatabaseConfig config) {
    try {
      return DriverManager.getConnection(
          config.buildJdbcUrl(), config.username(), config.password());
    } catch (final SQLException exception) {
      throw PersistenceException.becauseConnectionFailed(exception);
    }
  }

  public Connection createResilientConnection(
      final DatabaseConfig config, final Connection initialConnection) {
    final Connection[] holder = {initialConnection};
    return (Connection)
        Proxy.newProxyInstance(
            Connection.class.getClassLoader(),
            new Class<?>[] {Connection.class},
            (proxy, method, args) -> {
              if ("close".equals(method.getName())) {
                if (holder[0] != null) {
                  holder[0].close();
                  holder[0] = null;
                }
                return null;
              }
              if ("isClosed".equals(method.getName())) {
                return holder[0] == null || holder[0].isClosed();
              }
              if (holder[0] == null || holder[0].isClosed()) {
                holder[0] = createConnection(config);
              }
              try {
                return method.invoke(holder[0], args);
              } catch (final InvocationTargetException exception) {
                throw exception.getTargetException();
              }
            });
  }
}
