package com.ai.automation.infra.reference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.ai.automation.domain.model.AutomationSchedule;
import com.ai.automation.domain.repository.AutomationScheduleRepository;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.service.reference.ResourceReferenceQuery;
import com.ai.pipeline.domain.model.PipelineTemplate;
import com.ai.pipeline.domain.model.PipelineTemplateRevision;
import com.ai.pipeline.domain.repository.PipelineTemplateRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("AutomationScheduleReferenceContributor")
class AutomationScheduleReferenceContributorTest {

  private static final OwnerId OWNER = OwnerId.parseKey("c:client-1");

  @Mock private AutomationScheduleRepository scheduleRepository;
  @Mock private PipelineTemplateRepository templateRepository;
  @InjectMocks private AutomationScheduleReferenceContributor contributor;

  @Test
  @DisplayName("should report the schedules that pin any revision of the template")
  void shouldReportTheSchedulesThatPinAnyRevisionOfTheTemplate() {
    PipelineTemplate template =
        PipelineTemplate.createTemplate(
            OWNER.getValue(), "Daily", null, List.of("research"), null, "Brief", null);
    PipelineTemplateRevision revision = template.publish();
    AutomationSchedule schedule =
        AutomationSchedule.createSchedule(
            OWNER.getValue(),
            "Morning",
            "0 0 9 * * *",
            "UTC",
            revision.getId().toString(),
            "me@example.com",
            "Summarize",
            Instant.parse("2026-01-01T00:00:00Z"));
    when(templateRepository.findByIdAndOwnerId(template.getId(), OWNER))
        .thenReturn(Optional.of(template));
    when(scheduleRepository.findAllByOwnerIdAndPipelineTemplateRevisionIdIn(
            OWNER, List.of(revision.getId())))
        .thenReturn(List.of(schedule));

    assertThat(contributor.resourceType()).isEqualTo(ResourceReferenceQuery.PIPELINE_TEMPLATE);
    assertThat(contributor.findReferences(OWNER, template.getId().toString()))
        .containsExactly(
            ResourceReference.createReference("automationSchedule", schedule.getId().toString()));
  }

  @Test
  @DisplayName("should report nothing for a template that was never published")
  void shouldReportNothingForATemplateThatWasNeverPublished() {
    PipelineTemplate template =
        PipelineTemplate.createTemplate(
            OWNER.getValue(), "Daily", null, List.of("research"), null, "Brief", null);
    when(templateRepository.findByIdAndOwnerId(template.getId(), OWNER))
        .thenReturn(Optional.of(template));

    assertThat(contributor.findReferences(OWNER, template.getId().toString())).isEmpty();
  }
}
