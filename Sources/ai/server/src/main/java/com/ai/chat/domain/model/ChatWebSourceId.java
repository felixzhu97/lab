package com.ai.chat.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Composite key of a cited web source row, keyed by conversation and content hash. */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
@AllArgsConstructor
public class ChatWebSourceId implements Serializable {

  @Column(name = "conversation_id", length = 36, nullable = false)
  private String conversationId;

  @Column(name = "content_hash", length = 64, nullable = false)
  private String contentHash;
}
