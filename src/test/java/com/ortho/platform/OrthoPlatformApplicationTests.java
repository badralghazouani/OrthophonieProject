package com.ortho.platform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Boots the full context against in-memory H2: this exercises Liquibase migrations and Hibernate's
 * {@code ddl-auto: validate}, so it fails if any entity mapping drifts from the schema.
 *
 * <p>Shares the same context configuration as the other integration tests (hence
 * {@code @AutoConfigureMockMvc}) so Spring reuses a single cached context — and runs Liquibase once
 * against the shared in-memory database.
 */
@SpringBootTest
@AutoConfigureMockMvc
class OrthoPlatformApplicationTests {

    @Test
    void contextLoads() {}
}
