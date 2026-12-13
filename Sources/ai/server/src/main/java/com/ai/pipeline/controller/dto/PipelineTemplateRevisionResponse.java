package com.ai.pipeline.controller.dto;

import com.ai.pipeline.domain.model.PipelineTemplateRevision;
import java.time.Instant;
import java.util.List;

/** Response for a published, immutable pipeline template revision. */
public record PipelineTemplateRevisionResponse(
    String id,
    int version,
    List<String> agentTypes,
    String topic,
    String brief,
    Instant createdAt) {

  /** Builds a response from a revision. */
  public static PipelineTemplateRevisionResponse createResponse(PipelineTemplateRevision revision) {
    return new PipelineTemplateRevisionResponse(
        revision.getId().toString(),
        revision.getVersion(),
        revision.getAgentTypes(),
        revision.getTopic(),
        revision.getBrief(),
        revision.getCreatedAt());
  }
}
