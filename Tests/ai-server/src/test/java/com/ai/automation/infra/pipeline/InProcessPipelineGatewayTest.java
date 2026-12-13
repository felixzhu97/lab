package com.ai.automation.infra.pipeline;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ai.common.domain.model.OwnerId;
import com.ai.pipeline.domain.model.AgentPipeline;
import com.ai.pipeline.domain.model.PipelineTemplate;
import com.ai.pipeline.domain.model.PipelineTemplateRevision;
import com.ai.pipeline.domain.model.PipelineTemplateRevisionId;
import com.ai.pipeline.domain.repository.PipelineTemplateRepository;
import com.ai.pipeline.service.PipelineService;
import com.lab.errors.DomainException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("InProcessPipelineGateway")
class InProcessPipelineGatewayTest {

  private static final String OWNER = "c:client-1";

  @Mock private PipelineTemplateRepository repository;
  @Mock private PipelineService pipelineService;
  @InjectMocks private InProcessPipelineGateway gateway;

  @Test
  @DisplayName("should run the pinned revision snapshot, not the edited draft")
  void shouldRunThePinnedRevisionSnapshotNotTheEditedDraft() {
    PipelineTemplate template =
        PipelineTemplate.createTemplate(
            OWNER, "Daily", null, List.of("research", "analyst"), "Old topic", "Old brief", null);
    PipelineTemplateRevision revision = template.publish();
    template.updateDraft("Daily", null, List.of("writer"), "New topic", "New brief");
    when(repository.findByOwnerIdAndRevisionId(OwnerId.parseKey(OWNER), revision.getId()))
        .thenReturn(Optional.of(template));
    when(pipelineService.invokePipelineSync(any(), any(), eq(OWNER), eq("en"))).thenReturn("done");

    String result =
        gateway.runSavedTemplate(
            OWNER, revision.getId().toString(), PipelineTemplate.GENERIC_BRIEF, "en");

    ArgumentCaptor<AgentPipeline> pipeline = ArgumentCaptor.forClass(AgentPipeline.class);
    verify(pipelineService)
        .invokePipelineSync(eq("Old topic\n\nOld brief"), pipeline.capture(), eq(OWNER), eq("en"));
    assertThat(result).isEqualTo("done");
    assertThat(pipeline.getValue().resolveExecutionOrder())
        .extracting(node -> node.getAgentType().getValue())
        .containsExactly("research", "analyst");
  }

  @Test
  @DisplayName("should throw when the revision is not on a template the owner owns")
  void shouldThrowWhenTheRevisionIsNotOnATemplateTheOwnerOwns() {
    String revisionId = PipelineTemplateRevisionId.generateId().toString();

    assertThatThrownBy(() -> gateway.runSavedTemplate(OWNER, revisionId, "brief", "en"))
        .isInstanceOf(DomainException.class)
        .hasFieldOrPropertyWithValue("code", "PIPELINE_TEMPLATE_REVISION_NOT_FOUND");
  }

  @Test
  @DisplayName("should throw when the owning template is disabled")
  void shouldThrowWhenTheOwningTemplateIsDisabled() {
    PipelineTemplate template =
        PipelineTemplate.createTemplate(
            OWNER, "Daily", null, List.of("research"), null, "Brief", null);
    PipelineTemplateRevision revision = template.publish();
    template.disable();
    when(repository.findByOwnerIdAndRevisionId(OwnerId.parseKey(OWNER), revision.getId()))
        .thenReturn(Optional.of(template));
    String revisionId = revision.getId().toString();

    assertThatThrownBy(() -> gateway.runSavedTemplate(OWNER, revisionId, "brief", "en"))
        .isInstanceOf(DomainException.class);
  }
}
