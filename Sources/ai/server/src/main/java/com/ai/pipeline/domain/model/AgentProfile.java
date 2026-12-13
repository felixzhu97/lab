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
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Agent profile definition aggregate: a mutable draft plus append-only revisions. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class AgentProfile extends AbstractToggleableDescribedOwnerEntity<AgentProfileId> {

  private static final Pattern AGENT_TYPE_PATTERN = Pattern.compile("^[a-z][a-z0-9_-]{0,63}$");

  @NotBlank
  @Size(max = 64)
  @Column(nullable = false, length = 64, updatable = false)
  private String agentType;

  @NotBlank
  @Column(nullable = false, columnDefinition = "clob")
  private String systemPrompt;

  @Convert(converter = StringListJsonAttributeConverter.class)
  @Column(nullable = false, columnDefinition = "clob")
  private List<String> tools = new ArrayList<>();

  /** Append-only immutable revisions; the draft fields above are the only mutable surface. */
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
  @JoinColumn(name = "agent_profile_id", nullable = false)
  private List<AgentProfileRevision> revisions = new ArrayList<>();

  private AgentProfile(
      AgentProfileId id,
      String ownerId,
      String agentType,
      String name,
      String description,
      String systemPrompt,
      List<String> tools) {
    super(id, ownerId, name, description);
    this.agentType = requireAgentType(agentType);
    this.systemPrompt = DomainStrings.requireNonBlank(systemPrompt, "systemPrompt");
    this.tools = copyTools(tools);
  }

  /** Creates an enabled agent with a new id after validating its type key. */
  public static AgentProfile createAgent(
      String ownerId,
      String agentType,
      String name,
      String description,
      String systemPrompt,
      List<String> tools) {
    return new AgentProfile(
        AgentProfileId.generateId(), ownerId, agentType, name, description, systemPrompt, tools);
  }

  /** Replaces the draft fields only; published revisions stay untouched. */
  public AgentProfile updateDraft(
      String name, String description, String systemPrompt, List<String> tools) {
    rename(name);
    updateDescription(description);
    this.systemPrompt = DomainStrings.requireNonBlank(systemPrompt, "systemPrompt");
    this.tools = copyTools(tools);
    return this;
  }

  /** Publishes the draft as an immutable revision; a failed publish leaves zero revisions. */
  public AgentProfileRevision publish() {
    AgentProfileRevision revision =
        AgentProfileRevision.fromDraft(ownerId, revisions.size() + 1, systemPrompt, tools);
    revisions.add(revision);
    return revision;
  }

  /** Returns the published revisions as a read-only list. */
  public List<AgentProfileRevision> getRevisions() {
    return Collections.unmodifiableList(revisions);
  }

  /** Finds one of the profile's published revisions by id. */
  public Optional<AgentProfileRevision> findRevision(AgentProfileRevisionId revisionId) {
    return revisions.stream().filter(revision -> revision.getId().equals(revisionId)).findFirst();
  }

  /** Returns the most recently published revision, or empty when never published. */
  public Optional<AgentProfileRevision> findLatestRevision() {
    return revisions.stream().max(Comparator.comparingInt(AgentProfileRevision::getVersion));
  }

  /** Converts this agent profile into a single-runtime agent definition for the registry. */
  public AgentDefinition buildAgentDefinition() {
    return AgentDefinition.createDefinition(
        AgentType.createType(agentType),
        name,
        description,
        systemPrompt,
        getTools(),
        AgentDefinition.RUNTIME_SINGLE);
  }

  /** Tells whether this agent profile defines the agent type. */
  public boolean hasAgentType(AgentType type) {
    return type != null && agentType.equals(type.getValue());
  }

  /** Returns the tool keys as a read-only list. */
  public List<String> getTools() {
    return Collections.unmodifiableList(tools);
  }

  private static String requireAgentType(String agentType) {
    if (agentType == null || agentType.isBlank()) {
      throw new IllegalArgumentException("agentType cannot be blank");
    }
    String normalized = agentType.trim().toLowerCase(Locale.ROOT);
    if (!AGENT_TYPE_PATTERN.matcher(normalized).matches()) {
      throw new IllegalArgumentException("agentType must be lowercase alphanumeric with _ or -");
    }
    if ("supervisor".equals(normalized)) {
      throw new IllegalArgumentException("agentType cannot be supervisor");
    }
    return normalized;
  }

  private static List<String> copyTools(List<String> tools) {
    if (tools == null || tools.isEmpty()) {
      return new ArrayList<>();
    }
    List<String> copy = new ArrayList<>();
    for (String key : tools) {
      if (key != null && !key.isBlank()) {
        copy.add(key.trim());
      }
    }
    return copy;
  }
}
