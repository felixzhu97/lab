package com.ai.pipeline.controller.dto;

import com.ai.pipeline.domain.model.AgentProfileRevision;
import java.time.Instant;
import java.util.List;

/** Response for a published, immutable agent profile revision. */
public record AgentProfileRevisionResponse(
    String id, int version, String systemPrompt, List<String> tools, Instant createdAt) {

  /** Builds a response from a revision. */
  public static AgentProfileRevisionResponse createResponse(AgentProfileRevision revision) {
    return new AgentProfileRevisionResponse(
        revision.getId().toString(),
        revision.getVersion(),
        revision.getSystemPrompt(),
        revision.getTools(),
        revision.getCreatedAt());
  }
}
