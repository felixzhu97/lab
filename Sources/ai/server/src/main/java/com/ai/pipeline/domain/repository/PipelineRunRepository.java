package com.ai.pipeline.domain.repository;

import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.repository.OwnerPartitionedRepository;
import com.ai.pipeline.domain.model.PipelineRun;
import com.ai.pipeline.domain.model.PipelineRunId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository for pipeline runs pinned to a pipeline template revision, partitioned by owner. */
public interface PipelineRunRepository
    extends JpaRepository<PipelineRun, PipelineRunId>,
        OwnerPartitionedRepository<PipelineRun, PipelineRunId> {

  /** Lists the owner's runs pinned to the given template revision. */
  List<PipelineRun> findAllByOwnerIdAndPipelineTemplateRevisionId(
      OwnerId ownerId, String revisionId);
}
