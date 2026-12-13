package com.ai.automation.infra.reference;

import com.ai.automation.domain.repository.AutomationScheduleRepository;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.domain.repository.ResourceReferenceContributor;
import com.ai.common.service.reference.ResourceReferenceQuery;
import com.ai.pipeline.domain.model.PipelineTemplateId;
import com.ai.pipeline.domain.model.PipelineTemplateRevision;
import com.ai.pipeline.domain.model.PipelineTemplateRevisionId;
import com.ai.pipeline.domain.repository.PipelineTemplateRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Reports the automation schedules that pin a revision of a pipeline template. */
@Component
@RequiredArgsConstructor
public class AutomationScheduleReferenceContributor implements ResourceReferenceContributor {

  public static final String KIND = "automationSchedule";

  private final AutomationScheduleRepository scheduleRepository;
  private final PipelineTemplateRepository templateRepository;

  @Override
  public String resourceType() {
    return ResourceReferenceQuery.PIPELINE_TEMPLATE;
  }

  @Override
  @Transactional(readOnly = true)
  public List<ResourceReference> findReferences(OwnerId ownerId, String resourceId) {
    return templateRepository
        .findByIdAndOwnerId(PipelineTemplateId.parseId(resourceId), ownerId)
        .map(
            template -> {
              List<PipelineTemplateRevisionId> revisionIds =
                  template.getRevisions().stream().map(PipelineTemplateRevision::getId).toList();
              if (revisionIds.isEmpty()) {
                return List.<ResourceReference>of();
              }
              return scheduleRepository
                  .findAllByOwnerIdAndPipelineTemplateRevisionIdIn(ownerId, revisionIds)
                  .stream()
                  .map(
                      schedule ->
                          ResourceReference.createReference(KIND, schedule.getId().toString()))
                  .toList();
            })
        .orElse(List.of());
  }
}
