package com.ai.automation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ai.automation.domain.model.AutomationSchedule;
import com.ai.automation.domain.model.ScheduleKind;
import com.ai.automation.domain.repository.AutomationRunRepository;
import com.ai.automation.domain.repository.AutomationScheduleRepository;
import com.ai.automation.infra.config.AutomationProperties;
import com.ai.common.domain.model.OwnerId;
import com.ai.pipeline.domain.model.PipelineTemplate;
import com.ai.pipeline.domain.model.PipelineTemplateRevision;
import com.ai.pipeline.domain.model.PipelineTemplateRevisionId;
import com.ai.pipeline.domain.repository.PipelineTemplateRepository;
import com.lab.errors.DomainException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("AutomationService")
class AutomationServiceTest {

  private static final String OWNER = "c:client-1";

  @Mock private AutomationScheduleRepository scheduleRepository;
  @Mock private AutomationRunRepository runRepository;
  @Mock private PipelineTemplateRepository pipelineTemplateRepository;

  private AutomationService service;

  @BeforeEach
  void setUp() {
    service =
        new AutomationService(
            scheduleRepository,
            runRepository,
            pipelineTemplateRepository,
            new AutomationProperties());
  }

  @Test
  @DisplayName("should pin a schedule to a revision that exists on an owned template")
  void shouldPinAScheduleToARevisionThatExistsOnAnOwnedTemplate() {
    PipelineTemplate template =
        PipelineTemplate.createTemplate(
            OWNER, "Daily", null, List.of("research"), null, "Brief", null);
    PipelineTemplateRevision revision = template.publish();
    when(pipelineTemplateRepository.findByOwnerIdAndRevisionId(
            OwnerId.parseKey(OWNER), revision.getId()))
        .thenReturn(Optional.of(template));
    when(scheduleRepository.save(any(AutomationSchedule.class))).then(returnsFirstArg());

    AutomationSchedule schedule = createSchedule(revision.getId().toString());

    assertThat(schedule.getPipelineTemplateRevisionId()).isEqualTo(revision.getId());
  }

  @Test
  @DisplayName("should reject a schedule whose revision is unknown or not owned")
  void shouldRejectAScheduleWhoseRevisionIsUnknownOrNotOwned() {
    String unknown = PipelineTemplateRevisionId.generateId().toString();

    assertThatThrownBy(() -> createSchedule(unknown))
        .isInstanceOf(DomainException.class)
        .hasFieldOrPropertyWithValue("code", "PIPELINE_TEMPLATE_REVISION_NOT_FOUND");
    assertThatThrownBy(() -> createSchedule("not-a-uuid"))
        .isInstanceOf(DomainException.class)
        .hasFieldOrPropertyWithValue("code", "PIPELINE_TEMPLATE_REVISION_NOT_FOUND");
    verify(scheduleRepository, never()).save(any());
  }

  private AutomationSchedule createSchedule(String revisionId) {
    return service.createSchedule(
        OWNER,
        "Daily",
        ScheduleKind.CRON,
        "0 0 9 * * *",
        null,
        "UTC",
        revisionId,
        "me@example.com",
        "Summarize");
  }
}
