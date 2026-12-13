package com.ai.pipeline.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.service.reference.ResourceReferenceQuery;
import com.ai.pipeline.domain.model.PipelineTemplate;
import com.ai.pipeline.domain.model.PipelineTemplateId;
import com.ai.pipeline.domain.model.PipelineTemplateRevision;
import com.ai.pipeline.domain.model.PipelineTemplateRevisionId;
import com.ai.pipeline.domain.repository.PipelineTemplateRepository;
import com.lab.errors.DomainException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("PipelineTemplateService")
class PipelineTemplateServiceTest {

  private static final String CLIENT_ID = "c:client-1";
  private static final OwnerId OWNER = OwnerId.parseKey(CLIENT_ID);

  @Mock private PipelineTemplateRepository repository;
  @Mock private ResourceReferenceQuery resourceReferenceQuery;
  @InjectMocks private PipelineTemplateService useCase;

  @Test
  @DisplayName("should create template when name available")
  void shouldCreateTemplateWhenNameAvailable() {
    when(repository.save(any(PipelineTemplate.class))).then(returnsFirstArg());

    PipelineTemplate created =
        useCase.createTemplate(
            CLIENT_ID, "My flow", "desc", List.of("research", "analyst"), "topic", "brief", null);

    assertThat(created.getName()).isEqualTo("My flow");
    assertThat(created.getAgentTypes()).containsExactly("research", "analyst");
    verify(repository).save(created);
  }

  @Test
  @DisplayName("should throw when name conflict on create")
  void shouldThrowWhenNameConflictOnCreate() {
    when(repository.existsByOwnerIdAndNameIgnoringId(OWNER, "My flow", null)).thenReturn(true);

    assertThatThrownBy(
            () ->
                useCase.createTemplate(
                    CLIENT_ID, "My flow", "", List.of("analyst"), "", "other", null))
        .isInstanceOf(DomainException.class)
        .hasFieldOrPropertyWithValue("code", "PIPELINE_TEMPLATE_NAME_CONFLICT");
    verify(repository, never()).save(any());
  }

  @Test
  @DisplayName("should throw when get missing")
  void shouldThrowWhenGetMissing() {
    assertThatThrownBy(
            () -> useCase.getTemplate(CLIENT_ID, PipelineTemplateId.generateId().toString()))
        .isInstanceOf(DomainException.class)
        .hasFieldOrPropertyWithValue("code", "PIPELINE_TEMPLATE_NOT_FOUND");
  }

  @Test
  @DisplayName("should create localized template from catalog")
  void shouldCreateLocalizedTemplateFromCatalog() {
    when(repository.save(any(PipelineTemplate.class))).then(returnsFirstArg());

    PipelineTemplate english = useCase.createFromTemplate(CLIENT_ID, "competitiveIntel", "en");
    PipelineTemplate chinese = useCase.createFromTemplate(CLIENT_ID, "competitiveIntel", "zh");

    assertThat(english.getName()).isEqualTo("Competitive intelligence");
    assertThat(english.getAgentTypes()).containsExactly("research", "analyst");
    assertThat(english.getBuiltinTemplateId()).isEqualTo("competitiveIntel");
    assertThat(english.getBrief()).contains("Competitive Intelligence Brief");
    assertThat(chinese.getName()).isEqualTo("竞品情报");
    assertThat(chinese.getBrief()).contains("竞品情报简报");
  }

  @Test
  @DisplayName("should suffix name when create from template conflicts")
  void shouldSuffixNameWhenCreateFromTemplateConflicts() {
    when(repository.existsByOwnerIdAndNameIgnoringId(eq(OWNER), anyString(), isNull()))
        .thenAnswer(call -> "Competitive intelligence".equals(call.getArgument(1)));
    when(repository.save(any(PipelineTemplate.class))).then(returnsFirstArg());

    PipelineTemplate duplicate = useCase.createFromTemplate(CLIENT_ID, "competitiveIntel", "en");

    assertThat(duplicate.getName()).isEqualTo("Competitive intelligence (2)");
  }

  @Test
  @DisplayName("should disable template when set enabled false")
  void shouldDisableTemplateWhenSetEnabledFalse() {
    PipelineTemplate template =
        PipelineTemplate.createTemplate(
            CLIENT_ID, "My flow", "", List.of("analyst"), "", "brief", null);
    when(repository.findByIdAndOwnerId(template.getId(), OWNER)).thenReturn(Optional.of(template));
    when(repository.save(template)).thenReturn(template);

    PipelineTemplate updated = useCase.setEnabled(CLIENT_ID, template.getId().toString(), false);

    assertThat(updated.isEnabled()).isFalse();
  }

  @Test
  @DisplayName("should return a revision by id and the latest one")
  void shouldReturnARevisionByIdAndTheLatestOne() {
    PipelineTemplate template =
        PipelineTemplate.createTemplate(
            CLIENT_ID, "Flow", null, List.of("research"), null, "B", null);
    PipelineTemplateRevision first = template.publish();
    template.updateDraft("Flow", null, List.of("analyst"), null, "B2");
    PipelineTemplateRevision second = template.publish();
    String id = template.getId().toString();
    when(repository.findByIdAndOwnerId(template.getId(), OWNER)).thenReturn(Optional.of(template));

    assertThat(useCase.getRevision(CLIENT_ID, id, first.getId().toString())).isSameAs(first);
    assertThat(useCase.getLatestRevision(CLIENT_ID, id)).isSameAs(second);
    assertThat(first.getOwnerIdValue()).isEqualTo(CLIENT_ID);
  }

  @Test
  @DisplayName("should throw when revision missing or template never published")
  void shouldThrowWhenRevisionMissingOrTemplateNeverPublished() {
    PipelineTemplate template =
        PipelineTemplate.createTemplate(
            CLIENT_ID, "Flow", null, List.of("research"), null, "B", null);
    String id = template.getId().toString();
    when(repository.findByIdAndOwnerId(template.getId(), OWNER)).thenReturn(Optional.of(template));

    assertThatThrownBy(
            () ->
                useCase.getRevision(
                    CLIENT_ID, id, PipelineTemplateRevisionId.generateId().toString()))
        .isInstanceOf(DomainException.class)
        .hasFieldOrPropertyWithValue("code", "PIPELINE_TEMPLATE_REVISION_NOT_FOUND");
    assertThatThrownBy(() -> useCase.getLatestRevision(CLIENT_ID, id))
        .isInstanceOf(DomainException.class)
        .hasFieldOrPropertyWithValue("code", "PIPELINE_TEMPLATE_REVISION_NOT_FOUND");
  }

  @Test
  @DisplayName("should list references through the aggregated query once the template is owned")
  void shouldListReferencesThroughTheAggregatedQueryOnceTheTemplateIsOwned() {
    PipelineTemplate template =
        PipelineTemplate.createTemplate(
            CLIENT_ID, "Flow", null, List.of("research"), null, "B", null);
    String id = template.getId().toString();
    when(repository.findByIdAndOwnerId(template.getId(), OWNER)).thenReturn(Optional.of(template));
    List<ResourceReference> references =
        List.of(ResourceReference.createReference("automationSchedule", "s-1"));
    when(resourceReferenceQuery.list(ResourceReferenceQuery.PIPELINE_TEMPLATE, OWNER, id))
        .thenReturn(references);

    assertThat(useCase.listReferences(CLIENT_ID, id)).isEqualTo(references);
  }
}
