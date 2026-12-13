package com.ai.common.domain.repository;

import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import java.util.List;

/**
 * Outbound SPI through which a feature module reports the dependents that pin revisions of a
 * definition owned by another module, so a definition never depends on its dependents.
 *
 * @see <a href="https://google.aip.dev/156">AIP-156</a>
 */
public interface ResourceReferenceContributor {

  /** Returns the definition type reported on: skill, pipelineTemplate or agentProfile. */
  String resourceType();

  /** Lists the owner's dependents that pin any revision of the definition. */
  List<ResourceReference> findReferences(OwnerId ownerId, String resourceId);
}
