package com.aksora.security;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * Konteks test khusus keamanan: tanpa database, JPA, atau Flyway.
 * Memakai {@link TestComponent} agar dikecualikan dari component scan
 * {@code AksoraApplicationTests}, sementara {@link SpringBootConfiguration}
 * menjaga agar {@link SecurityPathRulesTest} tidak memuat {@code AksoraApplication}.
 */
@SpringBootConfiguration
@TestComponent
@ComponentScan(basePackages = "com.aksora.security")
@Import(TestSecurityController.class)
@EnableAutoConfiguration(exclude = {
        DataSourceAutoConfiguration.class,
        DataSourceTransactionManagerAutoConfiguration.class,
        FlywayAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class,
        TransactionAutoConfiguration.class
})
public class TestSecurityApplication {
}
