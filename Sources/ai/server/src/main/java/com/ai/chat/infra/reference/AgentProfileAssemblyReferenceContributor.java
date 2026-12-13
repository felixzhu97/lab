package com.ai.chat.infra.reference;

import com.ai.chat.domain.repository.SessionAssemblyRepository;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.domain.repository.ResourceReferenceContributor;
import com.ai.common.service.reference.ResourceReferenceQuery;
import com.ai.pipeline.domain.model.AgentProfileId;
import com.ai.pipeline.domain.model.AgentProfileRevision;
import com.ai.pipeline.domain.repository.AgentProfileRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Reports the session assemblies that pin a revision of an agent profile. */
@Component
@RequiredArgsConstructor
public class AgentProfileAssemblyReferenceContributor implements ResourceReferenceContributor {

  private final SessionAssemblyRepository assemblyRepository;
  private final AgentProfileRepository agentProfileRepository;

  @Override
  public String resourceType() {
    return ResourceReferenceQuery.AGENT_PROFILE;
  }

  @Override
  @Transactional(readOnly = true)
  public List<ResourceReference> findReferences(OwnerId ownerId, String resourceId) {
    return agentProfileRepository
        .findByIdAndOwnerId(AgentProfileId.parseId(resourceId), ownerId)
        .map(
            profile -> {
              List<String> revisionIds =
                  profile.getRevisions().stream()
                      .map(AgentProfileRevision::getId)
                      .map(Object::toString)
                      .toList();
              if (revisionIds.isEmpty()) {
                return List.<ResourceReference>of();
              }
              return assemblyRepository
                  .findAllByOwnerIdAndAgentProfileRevisionIdIn(ownerId, revisionIds)
                  .stream()
                  .map(
                      assembly ->
                          ResourceReference.createReference(
                              SessionAssemblyReferenceContributor.KIND,
                              assembly.getId().toString()))
                  .toList();
            })
        .orElse(List.of());
  }
}
