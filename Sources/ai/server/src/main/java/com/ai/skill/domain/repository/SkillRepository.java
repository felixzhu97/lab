package com.ai.skill.domain.repository;

import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.repository.OwnerScopedRepository;
import com.ai.skill.domain.model.Skill;
import com.ai.skill.domain.model.SkillId;
import com.ai.skill.domain.model.SkillRevisionId;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/** Owner-scoped repository for skills, including lookup of enabled skills by id or revision id. */
public interface SkillRepository extends OwnerScopedRepository<Skill, SkillId> {

  /** Lists the owner's skills that are on and match the ids. */
  List<Skill> findAllByOwnerIdAndEnabledTrueAndIdIn(OwnerId ownerId, Collection<SkillId> ids);

  /** Lists the owner's skills that are on and match the ids; no ids means no skills. */
  default List<Skill> findEnabledByOwnerIdAndIds(OwnerId ownerId, List<SkillId> ids) {
    return ids == null || ids.isEmpty()
        ? List.of()
        : findAllByOwnerIdAndEnabledTrueAndIdIn(ownerId, ids);
  }

  /** Lists the owner's skills that are on and published any of the revision ids. */
  @Query(
      """
      SELECT DISTINCT s FROM Skill s JOIN s.revisions r
      WHERE s.ownerId = ?1 AND s.enabled = true AND r.id IN ?2
      """)
  List<Skill> findAllByOwnerIdAndEnabledTrueAndRevisionIdIn(
      OwnerId ownerId, Collection<SkillRevisionId> revisionIds);

  /** Lists the owner's skills that are on and published any of the revisions; none means none. */
  default List<Skill> findEnabledByOwnerIdAndRevisionIds(
      OwnerId ownerId, List<SkillRevisionId> revisionIds) {
    return revisionIds == null || revisionIds.isEmpty()
        ? List.of()
        : findAllByOwnerIdAndEnabledTrueAndRevisionIdIn(ownerId, revisionIds);
  }

  /** Moves every revision row of one owner to another, in step with the skills' owner. */
  @Modifying(flushAutomatically = true)
  @Query("UPDATE SkillRevision r SET r.ownerId = ?2 WHERE r.ownerId = ?1")
  int reassignRevisionOwnerId(OwnerId from, OwnerId to);

  /** Deletes every revision row of the owner; run before deleting the skills themselves. */
  @Modifying(flushAutomatically = true)
  @Query("DELETE FROM SkillRevision r WHERE r.ownerId = ?1")
  int deleteAllRevisionsByOwnerId(OwnerId ownerId);
}
