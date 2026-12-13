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

/** Immutable published snapshot of a {@link PipelineTemplate} draft. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class PipelineTemplateRevision
    extends AbstractOwnerAwareImmutable<PipelineTemplateRevisionId> {

  /** Ordinal position in the publish sequence; 1 is the first published revision. */
  @Column(nullable = false)
  private int version;

  @Convert(converter = StringListJsonAttributeConverter.class)
  @Column(nullable = false, columnDefinition = "clob")
  private List<String> agentTypes = new ArrayList<>();

  @Column(length = 200)
  private String topic;

  @Column(nullable = false, columnDefinition = "clob")
  private String brief;

  @Column(length = 64)
  private String builtinTemplateId;

  private PipelineTemplateRevision(
      OwnerId ownerId,
      int version,
      List<String> agentTypes,
      String topic,
      String brief,
      String builtinTemplateId) {
    super(PipelineTemplateRevisionId.generateId(), ownerId);
    this.version = version;
    this.agentTypes = new ArrayList<>(agentTypes == null ? List.of() : agentTypes);
    this.topic = topic;
    this.brief = brief;
    this.builtinTemplateId = builtinTemplateId;
  }

  /** Snapshots the draft fields into an immutable revision owned by the parent's owner. */
  public static PipelineTemplateRevision fromDraft(
      OwnerId ownerId,
      int version,
      List<String> agentTypes,
      String topic,
      String brief,
      String builtinTemplateId) {
    return new PipelineTemplateRevision(
        ownerId, version, agentTypes, topic, brief, builtinTemplateId);
  }

  /** Returns the agent types as a read-only list. */
  public List<String> getAgentTypes() {
    return Collections.unmodifiableList(agentTypes == null ? List.of() : agentTypes);
  }
}
