package com.ai.chat.domain.model;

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

/** Immutable runnable assembly that pins ordered skill revisions and an optional agent revision. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class SessionAssembly extends AbstractOwnerAwareImmutable<SessionAssemblyId> {

  @Convert(converter = StringListJsonAttributeConverter.class)
  @Column(nullable = false, columnDefinition = "clob")
  private List<String> skillRevisionIds = new ArrayList<>();

  @Column(length = 64)
  private String agentProfileRevisionId;

  private SessionAssembly(
      OwnerId ownerId, List<String> skillRevisionIds, String agentProfileRevisionId) {
    super(SessionAssemblyId.generateId(), ownerId);
    this.skillRevisionIds =
        new ArrayList<>(skillRevisionIds == null ? List.of() : skillRevisionIds);
    this.agentProfileRevisionId = agentProfileRevisionId;
  }

  /** Assembles an immutable runnable configuration from pinned revision ids. */
  public static SessionAssembly assemble(
      OwnerId ownerId, List<String> skillRevisionIds, String agentProfileRevisionId) {
    return new SessionAssembly(ownerId, skillRevisionIds, agentProfileRevisionId);
  }

  /** Returns the pinned skill revision ids as a read-only list. */
  public List<String> getSkillRevisionIds() {
    return Collections.unmodifiableList(skillRevisionIds == null ? List.of() : skillRevisionIds);
  }
}
