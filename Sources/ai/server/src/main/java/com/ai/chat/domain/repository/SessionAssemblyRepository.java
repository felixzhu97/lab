package com.ai.chat.domain.repository;

import com.ai.chat.domain.model.SessionAssembly;
import com.ai.chat.domain.model.SessionAssemblyId;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.repository.OwnerPartitionedRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repository for session assemblies that pin skill/agent revisions, partitioned by owner. */
public interface SessionAssemblyRepository
    extends JpaRepository<SessionAssembly, SessionAssemblyId>,
        OwnerPartitionedRepository<SessionAssembly, SessionAssemblyId> {

  /** Finds the owner's assembly by id. */
  Optional<SessionAssembly> findByIdAndOwnerId(SessionAssemblyId id, OwnerId ownerId);

  /** Finds the owner's assemblies whose pinned skill revisions include the given revision id. */
  @Query(
      value =
          """
          SELECT * FROM session_assembly
          WHERE owner_id = :ownerId AND skill_revision_ids LIKE CONCAT('%', :revisionId, '%')
          """,
      nativeQuery = true)
  List<SessionAssembly> findAllByOwnerIdAndSkillRevisionId(
      @Param("ownerId") String ownerId, @Param("revisionId") String revisionId);

  /** Finds the owner's assemblies that pin any of the agent profile revisions. */
  List<SessionAssembly> findAllByOwnerIdAndAgentProfileRevisionIdIn(
      OwnerId ownerId, Collection<String> agentProfileRevisionIds);
}
