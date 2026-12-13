#!/usr/bin/env bash
# Regenerates the versioned Liquibase changelog from the JPA entities, using the official
# Liquibase CLI (`generate-changelog`) to reverse-engineer the Hibernate-created H2 schema.
# Usage: ./scripts/generate-liquibase.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DB="$ROOT/Sources/ai/server/build/schema-db"

echo "1/2  materializing the schema with Hibernate (ddl-auto=create) ..."
rm -f "$DB.mv.db" "$DB.trace.db"
(cd "$ROOT" && ./gradlew :ai-server:test --tests "com.ai.SchemaExportTest" --rerun-tasks -q)

echo "2/2  reverse-engineering the schema with the official Liquibase CLI ..."
rm -f "$ROOT/Sources/ai/server/src/main/resources/db/changelog/0.1.xml"
(cd "$ROOT/Sources/ai/server" && "$ROOT/gradlew" :ai-server:generateLiquibaseChangelog -q)

echo "done: Sources/ai/server/src/main/resources/db/changelog/0.1.xml"
