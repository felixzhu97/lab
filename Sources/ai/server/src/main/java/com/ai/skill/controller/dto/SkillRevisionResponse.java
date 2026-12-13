package com.ai.skill.controller.dto;

import com.ai.skill.domain.model.SkillRevision;
import java.time.Instant;
import java.util.List;

/** Response for a published, immutable skill revision. */
public record SkillRevisionResponse(
    String id, int version, String instructions, List<String> allowedTools, Instant createdAt) {

  /** Builds a response from a revision. */
  public static SkillRevisionResponse createResponse(SkillRevision revision) {
    return new SkillRevisionResponse(
        revision.getId().toString(),
        revision.getVersion(),
        revision.getInstructions(),
        revision.getAllowedTools(),
        revision.getCreatedAt());
  }
}
