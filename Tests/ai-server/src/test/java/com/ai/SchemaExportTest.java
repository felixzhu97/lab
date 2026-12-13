package com.ai;

import com.ai.testsupport.AbstractDataJpaTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

/**
 * Boots Hibernate against a file H2 to materialize the schema, so the official Liquibase CLI can
 * reverse-engineer it with {@code generate-changelog}. Liquibase itself stays disabled here.
 */
@TestPropertySource(
    properties = {
      "spring.datasource.url=jdbc:h2:file:./build/schema-db",
      "spring.jpa.hibernate.ddl-auto=create",
      "spring.liquibase.enabled=false"
    })
class SchemaExportTest extends AbstractDataJpaTest {

  @Test
  @DisplayName("materializes the schema for the Liquibase changelog generator")
  void materializesSchema() {}
}
