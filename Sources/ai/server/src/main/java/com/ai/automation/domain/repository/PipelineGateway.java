package com.ai.automation.domain.repository;

/** Runs a published pipeline template revision and returns plain text for email delivery. */
public interface PipelineGateway {
  /**
   * Runs the owner's published pipeline template revision and returns its answer. The run reads the
   * immutable revision snapshot, never the mutable template draft.
   */
  String runSavedTemplate(
      String ownerId, String pipelineTemplateRevisionId, String brief, String language);
}
