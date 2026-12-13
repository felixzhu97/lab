package com.ai.pipeline.domain.repository;

import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.repository.OwnerScopedRepository;
import com.ai.pipeline.domain.model.PipelineTemplate;
import com.ai.pipeline.domain.model.PipelineTemplateId;
import com.ai.pipeline.domain.model.PipelineTemplateRevisionId;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/** Persists saved pipeline templates scoped by owner and unique by name. */
public interface PipelineTemplateRepository
    extends OwnerScopedRepository<PipelineTemplate, PipelineTemplateId> {

  /** Finds the owner's template that published the revision. */
  @Query(
      """
      SELECT t FROM PipelineTemplate t JOIN t.revisions r
      WHERE t.ownerId = ?1 AND r.id = ?2
      """)
  Optional<PipelineTemplate> findByOwnerIdAndRevisionId(
      OwnerId ownerId, PipelineTemplateRevisionId revisionId);

  /** Moves every revision row of one owner to another, in step with the templates' owner. */
  @Modifying(flushAutomatically = true)
  @Query("UPDATE PipelineTemplateRevision r SET r.ownerId = ?2 WHERE r.ownerId = ?1")
  int reassignRevisionOwnerId(OwnerId from, OwnerId to);

  /** Deletes every revision row of the owner; run before deleting the templates themselves. */
  @Modifying(flushAutomatically = true)
  @Query("DELETE FROM PipelineTemplateRevision r WHERE r.ownerId = ?1")
  int deleteAllRevisionsByOwnerId(OwnerId ownerId);
}
