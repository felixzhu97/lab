package com.ai.pipeline.domain.model;

import com.ai.common.domain.model.AbstractOwnerAwareEntity;
import com.ai.common.domain.model.OwnerId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Fact of one pipeline run, pinned to the pipeline template revision it executed.
 *
 * <p>TODO: nothing writes runs yet; a references contributor lands with the run orchestration.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class PipelineRun extends AbstractOwnerAwareEntity<PipelineRunId> {

  @Column(nullable = false, length = 64)
  private String pipelineTemplateRevisionId;

  @Column(nullable = false, length = 40)
  private String status;

  @Column(columnDefinition = "clob")
  private String inputSummary;

  @Column(columnDefinition = "clob")
  private String outputSummary;

  private PipelineRun(
      OwnerId ownerId,
      String pipelineTemplateRevisionId,
      String status,
      String inputSummary,
      String outputSummary) {
    super(PipelineRunId.generateId(), ownerId);
    this.pipelineTemplateRevisionId = pipelineTemplateRevisionId;
    this.status = status;
    this.inputSummary = inputSummary;
    this.outputSummary = outputSummary;
  }

  /** Starts a run for the owner, pinned to the given revision. */
  public static PipelineRun start(
      OwnerId ownerId, String pipelineTemplateRevisionId, String inputSummary) {
    return new PipelineRun(ownerId, pipelineTemplateRevisionId, "RUNNING", inputSummary, null);
  }

  /** Completes the run with an output excerpt. */
  public void complete(String outputSummary) {
    this.status = "COMPLETED";
    this.outputSummary = outputSummary;
  }
}
