package com.ai.skill.domain.model;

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

/** Immutable published snapshot of a {@link Skill} draft; edits never touch a published one. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class SkillRevision extends AbstractOwnerAwareImmutable<SkillRevisionId> {

  /** Ordinal position in the publish sequence; 1 is the first published revision. */
  @Column(nullable = false)
  private int version;

  @Column(nullable = false, columnDefinition = "clob")
  private String instructions;

  @Convert(converter = StringListJsonAttributeConverter.class)
  @Column(columnDefinition = "clob")
  private List<String> allowedTools = new ArrayList<>();

  private SkillRevision(
      OwnerId ownerId, int version, String instructions, List<String> allowedTools) {
    super(SkillRevisionId.generateId(), ownerId);
    this.version = version;
    this.instructions = instructions;
    this.allowedTools = new ArrayList<>(allowedTools == null ? List.of() : allowedTools);
  }

  /** Snapshots the draft fields into an immutable revision owned by the parent's owner. */
  public static SkillRevision fromDraft(
      OwnerId ownerId, int version, String instructions, List<String> allowedTools) {
    return new SkillRevision(ownerId, version, instructions, allowedTools);
  }

  /** Returns the allowed tools as a read-only list. */
  public List<String> getAllowedTools() {
    return Collections.unmodifiableList(allowedTools == null ? List.of() : allowedTools);
  }
}
