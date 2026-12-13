package com.ai.common.service.reference;

import static org.assertj.core.api.Assertions.assertThat;

import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.domain.repository.ResourceReferenceContributor;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ResourceReferenceQuery")
class ResourceReferenceQueryTest {

  private static final OwnerId OWNER = OwnerId.parseKey("c:client-1");

  @Test
  @DisplayName("should collect references only from contributors of the requested type")
  void shouldCollectReferencesOnlyFromContributorsOfTheRequestedType() {
    ResourceReferenceQuery query =
        new ResourceReferenceQuery(
            List.of(
                contributor("skill", "sessionAssembly", "a-1"),
                contributor("skill", "sessionAssembly", "a-2"),
                contributor("pipelineTemplate", "automationSchedule", "s-1")));

    assertThat(query.list("skill", OWNER, "skill-1"))
        .containsExactly(
            ResourceReference.createReference("sessionAssembly", "a-1"),
            ResourceReference.createReference("sessionAssembly", "a-2"));
    assertThat(query.list("agentProfile", OWNER, "agent-1")).isEmpty();
  }

  private static ResourceReferenceContributor contributor(String type, String kind, String id) {
    return new ResourceReferenceContributor() {
      @Override
      public String resourceType() {
        return type;
      }

      @Override
      public List<ResourceReference> findReferences(OwnerId ownerId, String resourceId) {
        return List.of(ResourceReference.createReference(kind, id));
      }
    };
  }
}
