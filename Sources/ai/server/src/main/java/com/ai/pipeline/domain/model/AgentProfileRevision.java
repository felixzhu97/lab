package com.ai.pipeline.domain.model;

import com.ai.common.domain.model.AbstractOwnerAwareImmutable;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.StringListJsonAttributeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Immutable published snapshot of an {@link AgentProfile} draft. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class AgentProfileRevision extends AbstractOwnerAwareImmutable<AgentProfileRevisionId> {

  /** Ordinal position in the publish sequence; 1 is the first published revision. */
  @Column(nullable = false)
  private int version;

  @Column(nullable = false, columnDefinition = "clob")
  private String systemPrompt;

  @Convert(converter = StringListJsonAttributeConverter.class)
  @Column(nullable = false, columnDefinition = "clob")
  private List<String> tools = new ArrayList<>();

  private AgentProfileRevision(
      OwnerId ownerId, int version, String systemPrompt, List<String> tools) {
    super(AgentProfileRevisionId.generateId(), ownerId);
    this.version = version;
    this.systemPrompt = systemPrompt;
    this.tools = new ArrayList<>(tools == null ? List.of() : tools);
  }

  /** Snapshots the draft fields into an immutable revision owned by the parent's owner. */
  public static AgentProfileRevision fromDraft(
      OwnerId ownerId, int version, String systemPrompt, List<String> tools) {
    return new AgentProfileRevision(ownerId, version, systemPrompt, tools);
  }

  /** Returns the tool keys as a read-only list. */
  public List<String> getTools() {
    return Collections.unmodifiableList(tools == null ? List.of() : tools);
  }
}
