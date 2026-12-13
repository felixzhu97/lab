package com.ai.pipeline.domain.model;

import com.ai.common.domain.model.AbstractToggleableDescribedOwnerEntity;
import com.ai.common.domain.model.DomainStrings;
import com.ai.common.domain.model.StringListJsonAttributeConverter;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Saved multi-agent pipeline template partitioned by owner key. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class PipelineTemplate extends AbstractToggleableDescribedOwnerEntity<PipelineTemplateId> {

  /** Brief used when the user has not written one; the pipelines canvas uses the same text. */
  public static final String GENERIC_BRIEF =
      "Follow the configured agent pipeline for the user task.";

  @Convert(converter = StringListJsonAttributeConverter.class)
  @Column(nullable = false, columnDefinition = "clob")
  private List<String> agentTypes = new ArrayList<>();

  @Size(max = 200)
  @Column(length = 200)
  private String topic;

  @NotBlank
  @Column(nullable = false, columnDefinition = "clob")
  private String brief;

  @Size(max = 64)
  @Column(length = 64)
  private String builtinTemplateId;

  /** Append-only immutable revisions; the draft fields above are the only mutable surface. */
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
  @JoinColumn(name = "pipeline_template_id", nullable = false)
  private List<PipelineTemplateRevision> revisions = new ArrayList<>();

  private PipelineTemplate(
      PipelineTemplateId id,
      String ownerId,
      String name,
      String description,
      List<String> agentTypes,
      String topic,
      String brief,
      String builtinTemplateId) {
    super(id, ownerId, name, description);
    this.agentTypes = copyAgentTypes(agentTypes);
    this.topic = normalizeTopic(topic);
    this.brief = DomainStrings.requireNonBlank(brief, "brief");
    this.builtinTemplateId = normalizeBuiltinTemplateId(builtinTemplateId);
  }

  /** Creates an enabled template with a new id, optionally linked to its catalog source. */
  public static PipelineTemplate createTemplate(
      String ownerId,
      String name,
      String description,
      List<String> agentTypes,
      String topic,
      String brief,
      String builtinTemplateId) {
    return new PipelineTemplate(
        PipelineTemplateId.generateId(),
        ownerId,
        name,
        description,
        agentTypes,
        topic,
        brief,
        builtinTemplateId);
  }

  /** Replaces the draft fields only; published revisions stay untouched. */
  public PipelineTemplate updateDraft(
      String name, String description, List<String> agentTypes, String topic, String brief) {
    rename(name);
    updateDescription(description);
    this.agentTypes = copyAgentTypes(agentTypes);
    this.topic = normalizeTopic(topic);
    this.brief = DomainStrings.requireNonBlank(brief, "brief");
    return this;
  }

  /** Publishes the draft as an immutable revision; a failed publish leaves zero revisions. */
  public PipelineTemplateRevision publish() {
    PipelineTemplateRevision revision =
        PipelineTemplateRevision.fromDraft(
            ownerId, revisions.size() + 1, agentTypes, topic, brief, builtinTemplateId);
    revisions.add(revision);
    return revision;
  }

  /** Returns the published revisions as a read-only list. */
  public List<PipelineTemplateRevision> getRevisions() {
    return Collections.unmodifiableList(revisions);
  }

  /** Finds one of the template's published revisions by id. */
  public Optional<PipelineTemplateRevision> findRevision(PipelineTemplateRevisionId revisionId) {
    return revisions.stream().filter(revision -> revision.getId().equals(revisionId)).findFirst();
  }

  /** Returns the most recently published revision, or empty when never published. */
  public Optional<PipelineTemplateRevision> findLatestRevision() {
    return revisions.stream().max(Comparator.comparingInt(PipelineTemplateRevision::getVersion));
  }

  /** Tells whether the template can be run, by hand or by a schedule. */
  public boolean isRunnable() {
    return isEnabled() && !agentTypes.isEmpty();
  }

  /** Builds a pipeline that runs the draft's agents one after another; not a runtime path. */
  public AgentPipeline buildLinearPipeline() {
    return buildLinearPipeline(agentTypes);
  }

  static AgentPipeline buildLinearPipeline(List<String> agentTypes) {
    List<AgentPipeline.PipelineNode> nodes = new ArrayList<>();
    List<AgentPipeline.PipelineEdge> edges = new ArrayList<>();
    for (int i = 0; i < agentTypes.size(); i++) {
      String id = "n" + i;
      nodes.add(AgentPipeline.PipelineNode.createNode(id, AgentType.createType(agentTypes.get(i))));
      if (i > 0) {
        edges.add(new AgentPipeline.PipelineEdge("n" + (i - 1), id));
      }
    }
    return AgentPipeline.createPipeline(nodes, edges);
  }

  /** Builds a pipeline that runs a published revision's agents one after another. */
  public AgentPipeline buildLinearPipelineFromRevision(PipelineTemplateRevision revision) {
    return buildLinearPipeline(revision.getAgentTypes());
  }

  /** Builds the first message of a run from the draft. */
  public String composeFirstMessage(String scheduleBrief) {
    return composeFirstMessage(topic, brief, scheduleBrief);
  }

  /**
   * Builds the first message of a run as {@code topic + "\n\n" + brief}, like the pipelines canvas.
   * A blank or generic schedule brief falls back to the template's short topic.
   */
  static String composeFirstMessage(
      String templateTopic, String templateBrief, String scheduleBrief) {
    String instructions = templateBrief == null ? "" : templateBrief.trim();
    String topic;
    if (isGenericBrief(scheduleBrief)) {
      topic = templateTopic == null ? "" : templateTopic.trim();
    } else {
      topic = scheduleBrief.trim();
    }
    if (instructions.isBlank()) {
      return topic.isBlank() ? GENERIC_BRIEF : topic;
    }
    if (!topic.isBlank() && topic.contains(instructions)) {
      return topic;
    }
    if (topic.isBlank()) {
      return instructions;
    }
    return topic + "\n\n" + instructions;
  }

  /** Builds the first message of a run from a published revision's topic and brief. */
  public String composeFirstMessageFromRevision(
      PipelineTemplateRevision revision, String scheduleBrief) {
    return composeFirstMessage(revision.getTopic(), revision.getBrief(), scheduleBrief);
  }

  /** Returns the agent types as a read-only list. */
  public List<String> getAgentTypes() {
    return Collections.unmodifiableList(agentTypes);
  }

  private static boolean isGenericBrief(String brief) {
    return brief == null
        || brief.isBlank()
        || brief.trim().toLowerCase(Locale.ROOT).equals(GENERIC_BRIEF.toLowerCase(Locale.ROOT));
  }

  private static String normalizeTopic(String topic) {
    return DomainStrings.normalizeDescription(topic, 200);
  }

  private static String normalizeBuiltinTemplateId(String builtinTemplateId) {
    if (builtinTemplateId == null || builtinTemplateId.isBlank()) {
      return null;
    }
    return builtinTemplateId.trim();
  }

  private static List<String> copyAgentTypes(List<String> agentTypes) {
    if (agentTypes == null || agentTypes.isEmpty()) {
      throw new IllegalArgumentException("Agent types cannot be empty");
    }
    List<String> normalized = new ArrayList<>();
    for (String type : agentTypes) {
      if (type == null || type.isBlank()) {
        continue;
      }
      AgentType agentType = AgentType.createType(type);
      if (agentType.isSupervisor()) {
        throw new IllegalArgumentException("Pipeline templates can only contain worker agents");
      }
      normalized.add(agentType.getValue());
    }
    if (normalized.isEmpty()) {
      throw new IllegalArgumentException("Agent types cannot be empty");
    }
    return normalized;
  }
}
