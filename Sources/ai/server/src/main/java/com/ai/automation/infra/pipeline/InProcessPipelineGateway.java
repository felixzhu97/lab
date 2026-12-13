package com.ai.automation.infra.pipeline;

import com.ai.automation.domain.repository.PipelineGateway;
import com.ai.common.domain.model.OwnerId;
import com.ai.pipeline.domain.model.PipelineTemplate;
import com.ai.pipeline.domain.model.PipelineTemplateRevision;
import com.ai.pipeline.domain.model.PipelineTemplateRevisionId;
import com.ai.pipeline.domain.repository.PipelineTemplateRepository;
import com.ai.pipeline.service.PipelineService;
import com.lab.errors.DomainException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Runs a published pipeline template revision in process as a linear agent pipeline built from the
 * revision snapshot, and returns its output.
 */
@Component
@RequiredArgsConstructor
public class InProcessPipelineGateway implements PipelineGateway {

  private final PipelineTemplateRepository pipelineTemplateRepository;
  private final PipelineService pipelineService;

  @Override
  @Transactional(readOnly = true)
  public String runSavedTemplate(
      String ownerId, String pipelineTemplateRevisionId, String brief, String language) {
    PipelineTemplate template =
        pipelineTemplateRepository
            .findByOwnerIdAndRevisionId(
                OwnerId.parseKey(ownerId),
                PipelineTemplateRevisionId.parseId(pipelineTemplateRevisionId))
            .filter(PipelineTemplate::isEnabled)
            .orElseThrow(() -> revisionNotFound(pipelineTemplateRevisionId));
    PipelineTemplateRevision revision =
        template
            .findRevision(PipelineTemplateRevisionId.parseId(pipelineTemplateRevisionId))
            .filter(found -> !found.getAgentTypes().isEmpty())
            .orElseThrow(() -> revisionNotFound(pipelineTemplateRevisionId));
    return pipelineService.invokePipelineSync(
        template.composeFirstMessageFromRevision(revision, brief),
        template.buildLinearPipelineFromRevision(revision),
        ownerId,
        language);
  }

  private static DomainException revisionNotFound(String pipelineTemplateRevisionId) {
    return DomainException.createNotFoundError(
        "PIPELINE_TEMPLATE_REVISION_NOT_FOUND",
        "Pipeline template revision not found: " + pipelineTemplateRevisionId);
  }
}
