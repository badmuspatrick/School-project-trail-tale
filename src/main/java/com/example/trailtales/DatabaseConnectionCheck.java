package com.example.trailtales;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

// A check that runs on start up to confirm that Spring connects to MariaDB.
@Component
@RequiredArgsConstructor
public class DatabaseConnectionCheck implements ApplicationRunner {

    // Datasource is MariaDB which is set in application.properties
    private final DataSource dataSource;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            System.out.println("Connected to: " + connection.getMetaData().getDatabaseProductName());
        }
    }
}
