package com.ai.chat.infra.reference;

import com.ai.chat.domain.repository.SessionAssemblyRepository;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.domain.repository.ResourceReferenceContributor;
import com.ai.common.service.reference.ResourceReferenceQuery;
import com.ai.skill.domain.model.SkillId;
import com.ai.skill.domain.model.SkillRevision;
import com.ai.skill.domain.repository.SkillRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Reports session assemblies pinning a skill revision (chat → skill, never the reverse). */
@Component
@RequiredArgsConstructor
public class SessionAssemblyReferenceContributor implements ResourceReferenceContributor {

  public static final String KIND = "sessionAssembly";

  private final SessionAssemblyRepository assemblyRepository;
  private final SkillRepository skillRepository;

  @Override
  public String resourceType() {
    return ResourceReferenceQuery.SKILL;
  }

  @Override
  @Transactional(readOnly = true)
  public List<ResourceReference> findReferences(OwnerId ownerId, String resourceId) {
    Map<String, ResourceReference> references = new LinkedHashMap<>();
    skillRepository
        .findByIdAndOwnerId(SkillId.parseId(resourceId), ownerId)
        .ifPresent(
            skill -> {
              for (SkillRevision revision : skill.getRevisions()) {
                assemblyRepository
                    .findAllByOwnerIdAndSkillRevisionId(
                        ownerId.getValue(), revision.getId().toString())
                    .forEach(
                        assembly ->
                            references.putIfAbsent(
                                assembly.getId().toString(),
                                ResourceReference.createReference(
                                    KIND, assembly.getId().toString())));
              }
            });
    return List.copyOf(references.values());
  }
}
