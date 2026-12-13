package com.ai.skill.service;

import com.ai.account.domain.event.GuestLinkedToAccountEvent;
import com.ai.account.domain.event.OwnerErasureRequestedEvent;
import com.ai.common.domain.model.DomainStrings;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.service.reference.ResourceReferenceQuery;
import com.ai.skill.domain.model.Skill;
import com.ai.skill.domain.model.SkillId;
import com.ai.skill.domain.model.SkillRevision;
import com.ai.skill.domain.model.SkillRevisionId;
import com.ai.skill.domain.repository.SkillRepository;
import com.lab.errors.DomainException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Skill use case that enforces per-owner unique names and derives names from templates. */
@Service
@Transactional
@RequiredArgsConstructor
public class SkillService {

  private final SkillRepository skillRepository;
  private final ResourceReferenceQuery resourceReferenceQuery;

  /** Lists the owner's skills. */
  public List<Skill> listSkills(String ownerId) {
    return skillRepository.findAllByOwnerIdOrderByNameAsc(OwnerId.parseKey(ownerId));
  }

  /**
   * Builds the "Active Skills" system prompt from the immutable snapshots of the pinned skill
   * revisions, in the given order. Instructions come from the revisions, never from the drafts;
   * unknown, invalid or revisions of disabled skills are ignored.
   */
  public Optional<String> buildSkillsPromptFromRevisions(
      String ownerId, List<String> skillRevisionIds) {
    List<SkillRevisionId> ids = parseRevisionIds(skillRevisionIds);
    if (ids.isEmpty()) {
      return Optional.empty();
    }
    List<Skill> skills =
        skillRepository.findEnabledByOwnerIdAndRevisionIds(OwnerId.parseKey(ownerId), ids);
    List<String> sections = new ArrayList<>();
    for (SkillRevisionId id : ids) {
      for (Skill skill : skills) {
        skill
            .findRevision(id)
            .ifPresent(revision -> sections.add(skill.buildPromptSection(revision)));
      }
    }
    return Optional.ofNullable(SkillSystemPromptBuilder.buildPromptFromSections(sections));
  }

  /**
   * Builds the "Active Skills" system prompt from the owner's enabled skill <em>drafts</em> among
   * {@code skillIds}; unknown, invalid or disabled ids are ignored.
   *
   * @deprecated drafts are mutable; runtime paths use {@link #buildSkillsPromptFromRevisions}
   */
  @Deprecated
  public Optional<String> buildSkillsPrompt(String ownerId, List<String> skillIds) {
    List<SkillId> ids = parseSkillIds(skillIds);
    if (ids.isEmpty()) {
      return Optional.empty();
    }
    List<Skill> skills = skillRepository.findEnabledByOwnerIdAndIds(OwnerId.parseKey(ownerId), ids);
    return Optional.ofNullable(SkillSystemPromptBuilder.buildPrompt(skills));
  }

  /** Lists the built-in skill templates. */
  public List<SkillTemplate> listTemplates(String language) {
    return SkillTemplateCatalog.listAll(language);
  }

  /** Returns the owner's skill. */
  public Skill getSkill(String ownerId, String id) {
    return findOwnedSkill(ownerId, id);
  }

  /** Creates a skill, rejecting a taken name. */
  public Skill createSkill(
      String ownerId,
      String name,
      String description,
      String instructions,
      List<String> allowedTools) {
    assertNameAvailable(ownerId, name, null);
    Skill skill = Skill.createSkill(ownerId, name, description, instructions, allowedTools);
    return skillRepository.save(skill);
  }

  /** Copies a built-in skill template into the owner's skills. */
  public Skill createFromTemplate(String ownerId, String templateId, String language) {
    SkillTemplate template =
        SkillTemplateCatalog.findById(templateId, language)
            .orElseThrow(
                () -> new IllegalArgumentException("Unknown skill template: " + templateId));
    return createSkill(
        ownerId,
        findNextAvailableName(ownerId, template.name()),
        template.description(),
        template.instructions(),
        template.allowedTools());
  }

  /** Replaces the owner's skill, keeping names unique per owner. */
  public Skill updateSkill(
      String ownerId,
      String id,
      String name,
      String description,
      String instructions,
      List<String> allowedTools) {
    Skill skill = findOwnedSkill(ownerId, id);
    assertNameAvailable(ownerId, name, skill.getId());
    skill.updateDraft(name, description, instructions, allowedTools);
    return skillRepository.save(skill);
  }

  /** Enables or disables the owner's skill. */
  public Skill setEnabled(String ownerId, String id, boolean enabled) {
    Skill skill = findOwnedSkill(ownerId, id);
    skill.updateEnabledState(enabled);
    return skillRepository.save(skill);
  }

  /** Deletes the owner's skill. */
  public void deleteSkill(String ownerId, String id) {
    findOwnedSkill(ownerId, id);
    skillRepository.deleteByIdAndOwnerId(SkillId.parseId(id), OwnerId.parseKey(ownerId));
  }

  /** Publishes the owner's skill draft as an append-only immutable revision. */
  public SkillRevision publish(String ownerId, String id) {
    Skill skill = findOwnedSkill(ownerId, id);
    SkillRevision revision = skill.publish();
    skillRepository.save(skill);
    return revision;
  }

  /** Lists the owner's skill revisions in publish order. */
  public List<SkillRevision> listRevisions(String ownerId, String id) {
    return findOwnedSkill(ownerId, id).getRevisions();
  }

  /** Returns one published revision of the owner's skill. */
  public SkillRevision getRevision(String ownerId, String id, String revisionId) {
    return findOwnedSkill(ownerId, id)
        .findRevision(parseRevisionId(revisionId))
        .orElseThrow(() -> revisionNotFound(revisionId));
  }

  /** Returns the most recently published revision of the owner's skill. */
  public SkillRevision getLatestRevision(String ownerId, String id) {
    return findOwnedSkill(ownerId, id)
        .findLatestRevision()
        .orElseThrow(() -> revisionNotFound("latest"));
  }

  /**
   * Enumerates resources that pin this skill's published revisions. Dependents are reported by
   * contributors from other modules, so skill never depends on chat (skill ↛ chat).
   */
  public List<ResourceReference> listReferences(String ownerId, String id) {
    findOwnedSkill(ownerId, id);
    return resourceReferenceQuery.list(ResourceReferenceQuery.SKILL, OwnerId.parseKey(ownerId), id);
  }

  private static SkillRevisionId parseRevisionId(String revisionId) {
    try {
      return SkillRevisionId.parseId(revisionId);
    } catch (IllegalArgumentException invalid) {
      throw revisionNotFound(revisionId);
    }
  }

  private static DomainException revisionNotFound(String revisionId) {
    return DomainException.createNotFoundError(
        "SKILL_REVISION_NOT_FOUND", "Skill revision not found: " + revisionId);
  }

  private static List<SkillRevisionId> parseRevisionIds(List<String> revisionIds) {
    List<SkillRevisionId> parsed = new ArrayList<>();
    if (revisionIds == null) {
      return parsed;
    }
    for (String revisionId : revisionIds) {
      if (revisionId == null || revisionId.isBlank()) {
        continue;
      }
      try {
        parsed.add(SkillRevisionId.parseId(revisionId));
      } catch (IllegalArgumentException expected) {
      }
    }
    return parsed;
  }

  private Skill findOwnedSkill(String ownerId, String id) {
    return skillRepository
        .findByIdAndOwnerId(SkillId.parseId(id), OwnerId.parseKey(ownerId))
        .orElseThrow(
            () -> DomainException.createNotFoundError("SKILL_NOT_FOUND", "Skill not found: " + id));
  }

  private void assertNameAvailable(String ownerId, String name, SkillId excludeId) {
    String normalized = DomainStrings.normalizeName(name);
    if (skillRepository.existsByOwnerIdAndNameIgnoringId(
        OwnerId.parseKey(ownerId), normalized, excludeId)) {
      throw DomainException.createConflictError(
          "SKILL_NAME_CONFLICT", "Skill name already exists: " + normalized);
    }
  }

  private String findNextAvailableName(String ownerId, String baseName) {
    OwnerId owner = OwnerId.parseKey(ownerId);
    return DomainStrings.copyNameCandidates(baseName, DomainStrings.DEFAULT_NAME_MAX)
        .filter(name -> !skillRepository.existsByOwnerIdAndNameIgnoringId(owner, name, null))
        .findFirst()
        .orElseGet(
            () ->
                DomainStrings.copyName(
                    baseName,
                    SkillId.generateId().toString().substring(0, 8),
                    DomainStrings.DEFAULT_NAME_MAX));
  }

  private static List<SkillId> parseSkillIds(List<String> skillIds) {
    List<SkillId> parsed = new ArrayList<>();
    if (skillIds == null) {
      return parsed;
    }
    for (String skillId : skillIds) {
      if (skillId == null || skillId.isBlank()) {
        continue;
      }
      try {
        parsed.add(SkillId.parseId(skillId.trim()));
      } catch (IllegalArgumentException expected) {
      }
    }
    return parsed;
  }

  @EventListener
  void handleOwnerErasureRequestedEvent(OwnerErasureRequestedEvent event) {
    skillRepository.deleteAllRevisionsByOwnerId(event.ownerId());
    skillRepository.deleteAllByOwnerId(event.ownerId());
  }

  @EventListener
  void handleGuestLinkedToAccountEvent(GuestLinkedToAccountEvent event) {
    skillRepository.reassignOwnerId(event.fromOwnerId(), event.toOwnerId());
    skillRepository.reassignRevisionOwnerId(event.fromOwnerId(), event.toOwnerId());
  }
}
