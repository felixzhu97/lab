package com.ai.common.service.reference;

import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.domain.repository.ResourceReferenceContributor;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Aggregates the contributors of a definition type into one reference list. */
@Service
@RequiredArgsConstructor
public class ResourceReferenceQuery {

  public static final String SKILL = "skill";
  public static final String PIPELINE_TEMPLATE = "pipelineTemplate";
  public static final String AGENT_PROFILE = "agentProfile";

  private final List<ResourceReferenceContributor> contributors;

  /** Lists every dependent the contributors of the type report for the owner's definition. */
  public List<ResourceReference> list(String resourceType, OwnerId ownerId, String resourceId) {
    return contributors.stream()
        .filter(contributor -> contributor.resourceType().equals(resourceType))
        .flatMap(contributor -> contributor.findReferences(ownerId, resourceId).stream())
        .toList();
  }
}
