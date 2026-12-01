package com.jcaa.usersmanagement;

import com.jcaa.usersmanagement.infrastructure.config.DependencyContainer;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.UserManagementCli;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Main {

  private static final Logger log = LoggerFactory.getLogger(Main.class);

  public static void main(final String[] args) {
    log.info("Starting Users Management System...");
    final DependencyContainer container = DependencyContainer.resilient();
    try (final Scanner scanner = new Scanner(System.in)) {
      final ConsoleIO console = new ConsoleIO(scanner, System.out);
      container.startupDatabaseError().ifPresent(error -> {
        console.println("  Warning: Could not connect to remote database: " + error);
        console.println("  The menu remains available; you can retry once the database is reachable.");
      });
      new UserManagementCli(
              container.userController(),
              container.ninoController(),
              container.reportController(),
              console)
          .start();
    }
  }
}
