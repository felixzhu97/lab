package com.ai.pipeline.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.service.reference.ResourceReferenceQuery;
import com.ai.pipeline.domain.model.AgentProfile;
import com.ai.pipeline.domain.model.AgentProfileRevision;
import com.ai.pipeline.domain.model.AgentProfileRevisionId;
import com.ai.pipeline.domain.repository.AgentProfileRepository;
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
@DisplayName("AgentProfileService")
class AgentProfileServiceTest {

  private static final String CLIENT_ID = "c:client-1";
  private static final OwnerId OWNER = OwnerId.parseKey(CLIENT_ID);

  @Mock private AgentProfileRepository repository;
  @Mock private ResourceReferenceQuery resourceReferenceQuery;
  @InjectMocks private AgentProfileService service;

  @Test
  @DisplayName("should return the owned profile and its revisions by id and latest")
  void shouldReturnTheOwnedProfileAndItsRevisionsByIdAndLatest() {
    AgentProfile profile = profile();
    final AgentProfileRevision first = profile.publish();
    profile.updateDraft("Researcher", null, "Prompt v2", List.of());
    AgentProfileRevision second = profile.publish();
    String id = profile.getId().toString();
    when(repository.findByIdAndOwnerId(profile.getId(), OWNER)).thenReturn(Optional.of(profile));

    assertThat(service.getAgent(CLIENT_ID, id)).isSameAs(profile);
    assertThat(service.getRevision(CLIENT_ID, id, first.getId().toString())).isSameAs(first);
    assertThat(service.getLatestRevision(CLIENT_ID, id)).isSameAs(second);
  }

  @Test
  @DisplayName("should throw when revision missing or profile never published")
  void shouldThrowWhenRevisionMissingOrProfileNeverPublished() {
    AgentProfile profile = profile();
    String id = profile.getId().toString();
    when(repository.findByIdAndOwnerId(profile.getId(), OWNER)).thenReturn(Optional.of(profile));

    assertThatThrownBy(
            () ->
                service.getRevision(CLIENT_ID, id, AgentProfileRevisionId.generateId().toString()))
        .isInstanceOf(DomainException.class)
        .hasFieldOrPropertyWithValue("code", "AGENT_PROFILE_REVISION_NOT_FOUND");
    assertThatThrownBy(() -> service.getLatestRevision(CLIENT_ID, id))
        .isInstanceOf(DomainException.class)
        .hasFieldOrPropertyWithValue("code", "AGENT_PROFILE_REVISION_NOT_FOUND");
  }

  @Test
  @DisplayName("should list references through the aggregated query once the profile is owned")
  void shouldListReferencesThroughTheAggregatedQueryOnceTheProfileIsOwned() {
    AgentProfile profile = profile();
    String id = profile.getId().toString();
    when(repository.findByIdAndOwnerId(profile.getId(), OWNER)).thenReturn(Optional.of(profile));
    List<ResourceReference> references =
        List.of(ResourceReference.createReference("sessionAssembly", "a-1"));
    when(resourceReferenceQuery.list(ResourceReferenceQuery.AGENT_PROFILE, OWNER, id))
        .thenReturn(references);

    assertThat(service.listReferences(CLIENT_ID, id)).isEqualTo(references);
  }

  private static AgentProfile profile() {
    return AgentProfile.createAgent(
        CLIENT_ID, "researcher", "Researcher", null, "Prompt v1", List.of());
  }
}
