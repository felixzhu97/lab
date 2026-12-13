package com.ai.pipeline.domain.repository;

import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.repository.OwnerPartitionedRepository;
import com.ai.pipeline.domain.model.AgentProfile;
import com.ai.pipeline.domain.model.AgentProfileId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

/** Persists agent profiles scoped by owner, with type keys unique per owner. */
public interface AgentProfileRepository
    extends OwnerPartitionedRepository<AgentProfile, AgentProfileId> {

  /** Finds the owner's agent profile by id. */
  Optional<AgentProfile> findByIdAndOwnerId(AgentProfileId id, OwnerId ownerId);

  /** Lists the owner's agent profiles by name. */
  List<AgentProfile> findAllByOwnerIdOrderByNameAsc(OwnerId ownerId);

  /** Lists the owner's agent profiles that are on, by name. */
  List<AgentProfile> findAllByOwnerIdAndEnabledTrueOrderByNameAsc(OwnerId ownerId);

  /** Tells whether the owner already has a agent profile with the type key. */
  boolean existsByOwnerIdAndAgentType(OwnerId ownerId, String agentType);

  /** Tells whether another of the owner's agent profiles already has the type key. */
  boolean existsByOwnerIdAndAgentTypeAndIdNot(OwnerId ownerId, String agentType, AgentProfileId id);

  /** Tells whether the owner has a agent profile with the type key other than {@code excludeId}. */
  default boolean existsByOwnerIdAndAgentTypeIgnoringId(
      OwnerId ownerId, String agentType, AgentProfileId excludeId) {
    return excludeId == null
        ? existsByOwnerIdAndAgentType(ownerId, agentType)
        : existsByOwnerIdAndAgentTypeAndIdNot(ownerId, agentType, excludeId);
  }

  /** Saves the agent and returns the stored copy. */
  AgentProfile save(AgentProfile agent);

  /** Deletes the owner's agent profile by id. */
  @Transactional
  void deleteByIdAndOwnerId(AgentProfileId id, OwnerId ownerId);

  /** Moves every revision row of one owner to another, in step with the profiles' owner. */
  @Modifying(flushAutomatically = true)
  @Query("UPDATE AgentProfileRevision r SET r.ownerId = ?2 WHERE r.ownerId = ?1")
  int reassignRevisionOwnerId(OwnerId from, OwnerId to);

  /** Deletes every revision row of the owner; run before deleting the profiles themselves. */
  @Modifying(flushAutomatically = true)
  @Query("DELETE FROM AgentProfileRevision r WHERE r.ownerId = ?1")
  int deleteAllRevisionsByOwnerId(OwnerId ownerId);
}
