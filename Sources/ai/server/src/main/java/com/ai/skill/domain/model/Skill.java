package com.ai.skill.domain.model;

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** User-defined skill aggregate partitioned by owner_id. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class Skill extends AbstractToggleableDescribedOwnerEntity<SkillId> {

  @NotBlank
  @Column(nullable = false, columnDefinition = "clob")
  private String instructions;

  @Convert(converter = StringListJsonAttributeConverter.class)
  @Column(columnDefinition = "clob")
  private List<String> allowedTools = new ArrayList<>();

  /** Append-only immutable revisions; the draft fields above are the only mutable surface. */
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
  @JoinColumn(name = "skill_id", nullable = false)
  private List<SkillRevision> revisions = new ArrayList<>();

  private Skill(
      SkillId id,
      String ownerId,
      String name,
      String description,
      String instructions,
      List<String> allowedTools) {
    super(id, ownerId, name, description);
    this.instructions = DomainStrings.requireNonBlank(instructions, "instructions");
    this.allowedTools = copyAllowedTools(allowedTools);
  }

  /** Creates a new enabled skill for the owner with a generated id. */
  public static Skill createSkill(
      String ownerId,
      String name,
      String description,
      String instructions,
      List<String> allowedTools) {
    return new Skill(SkillId.generateId(), ownerId, name, description, instructions, allowedTools);
  }

  /** Replaces the draft fields only; published revisions stay untouched. */
  public Skill updateDraft(
      String name, String description, String instructions, List<String> allowedTools) {
    rename(name);
    updateDescription(description);
    this.instructions = DomainStrings.requireNonBlank(instructions, "instructions");
    this.allowedTools = copyAllowedTools(allowedTools);
    return this;
  }

  /** Publishes the draft as an immutable revision; a failed publish leaves zero revisions. */
  public SkillRevision publish() {
    SkillRevision revision =
        SkillRevision.fromDraft(ownerId, revisions.size() + 1, instructions, allowedTools);
    revisions.add(revision);
    return revision;
  }

  /** Returns the published revisions as a read-only list. */
  public List<SkillRevision> getRevisions() {
    return Collections.unmodifiableList(revisions);
  }

  /** Finds one of the skill's published revisions by id. */
  public Optional<SkillRevision> findRevision(SkillRevisionId revisionId) {
    return revisions.stream().filter(revision -> revision.getId().equals(revisionId)).findFirst();
  }

  /** Returns the most recently published revision, or empty when never published. */
  public Optional<SkillRevision> findLatestRevision() {
    return revisions.stream().max(Comparator.comparingInt(SkillRevision::getVersion));
  }

  /**
   * Renders a published revision as a section of the chat system prompt. The name and description
   * only label the section; the instructions come from the immutable snapshot, never the draft.
   */
  public String buildPromptSection(SkillRevision revision) {
    StringBuilder section = new StringBuilder("### ").append(getName()).append('\n');
    if (getDescription() != null && !getDescription().isBlank()) {
      section.append(getDescription()).append('\n');
    }
    return section.append(revision.getInstructions()).toString();
  }

  /** Renders the skill draft as a section of the chat system prompt. */
  public String buildPromptSection() {
    StringBuilder section = new StringBuilder("### ").append(getName()).append('\n');
    if (getDescription() != null && !getDescription().isBlank()) {
      section.append(getDescription()).append('\n');
    }
    return section.append(instructions).toString();
  }

  /** Returns the allowed tools as a read-only list. */
  public List<String> getAllowedTools() {
    return Collections.unmodifiableList(allowedTools == null ? List.of() : allowedTools);
  }

  private static List<String> copyAllowedTools(List<String> allowedTools) {
    if (allowedTools == null || allowedTools.isEmpty()) {
      return new ArrayList<>();
    }
    return new ArrayList<>(allowedTools);
  }
}
