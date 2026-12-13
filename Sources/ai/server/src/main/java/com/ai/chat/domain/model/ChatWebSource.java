package com.ai.chat.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Persisted web sources cited by an assistant reply. The table is also read and written by the JDBC
 * {@code JdbcChatWebSourcesRepository}; this entity exists so Hibernate owns the schema.
 */
@Entity
@Table(name = "chat_web_source")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class ChatWebSource {

  @EmbeddedId private ChatWebSourceId id;

  @Column(name = "query", length = 512)
  private String query;

  @Lob
  @Column(name = "sources_json", nullable = false)
  private String sourcesJson;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  /** Creates a row for the given conversation, content hash and serialized sources. */
  public ChatWebSource(ChatWebSourceId id, String query, String sourcesJson) {
    this.id = id;
    this.query = query;
    this.sourcesJson = sourcesJson;
  }
}
