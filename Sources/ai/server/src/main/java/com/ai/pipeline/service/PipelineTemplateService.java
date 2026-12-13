package com.ai.pipeline.service;

import com.ai.account.domain.event.GuestLinkedToAccountEvent;
import com.ai.account.domain.event.OwnerErasureRequestedEvent;
import com.ai.common.domain.model.DomainStrings;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.service.reference.ResourceReferenceQuery;
import com.ai.pipeline.domain.model.PipelineTemplate;
import com.ai.pipeline.domain.model.PipelineTemplateId;
import com.ai.pipeline.domain.model.PipelineTemplateRevision;
import com.ai.pipeline.domain.model.PipelineTemplateRevisionId;
import com.ai.pipeline.domain.repository.PipelineTemplateRepository;
import com.lab.errors.DomainException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Manages a client's saved pipeline templates, including copies of built-in catalog templates. */
@Service
@Transactional
@RequiredArgsConstructor
public class PipelineTemplateService {

  private final PipelineTemplateRepository repository;
  private final ResourceReferenceQuery resourceReferenceQuery;

  /** Lists the built-in pipeline templates. */
  public List<BuiltinPipelineTemplate> listTemplates(String language) {
    return PipelineTemplateCatalog.listAll(language);
  }

  /** Lists the owner's saved pipelines. */
  public List<PipelineTemplate> listLibrary(String ownerId) {
    return repository.findAllByOwnerIdOrderByNameAsc(OwnerId.parseKey(ownerId));
  }

  /** Copies a built-in template into the owner's library. */
  public PipelineTemplate createFromTemplate(String ownerId, String templateId, String language) {
    BuiltinPipelineTemplate template =
        PipelineTemplateCatalog.findById(templateId, language)
            .orElseThrow(
                () -> new IllegalArgumentException("Unknown pipeline template: " + templateId));
    return createTemplate(
        ownerId,
        findNextAvailableName(ownerId, template.name()),
        template.description(),
        template.agentTypes(),
        template.topic(),
        template.brief(),
        template.id());
  }

  /** Saves a new Pipeline Template for the owner. */
  public PipelineTemplate createTemplate(
      String ownerId,
      String name,
      String description,
      List<String> agentTypes,
      String topic,
      String brief,
      String builtinTemplateId) {
    assertNameAvailable(ownerId, name, null);
    PipelineTemplate template =
        PipelineTemplate.createTemplate(
            ownerId, name, description, agentTypes, topic, brief, builtinTemplateId);
    return repository.save(template);
  }

  /** Replaces the owner's Pipeline Template content. */
  public PipelineTemplate updateTemplate(
      String ownerId,
      String id,
      String name,
      String description,
      List<String> agentTypes,
      String topic,
      String brief) {
    PipelineTemplate template = findOwned(ownerId, id);
    assertNameAvailable(ownerId, name, template.getId());
    template.updateDraft(name, description, agentTypes, topic, brief);
    return repository.save(template);
  }

  /** Enables or disables the owner's Pipeline Template. */
  public PipelineTemplate setEnabled(String ownerId, String id, boolean enabled) {
    PipelineTemplate template = findOwned(ownerId, id);
    template.updateEnabledState(enabled);
    return repository.save(template);
  }

  /** Deletes the owner's saved pipeline. */
  public void deleteTemplate(String ownerId, String id) {
    findOwned(ownerId, id);
    repository.deleteByIdAndOwnerId(PipelineTemplateId.parseId(id), OwnerId.parseKey(ownerId));
  }

  /** Returns the owner's saved pipeline. */
  public PipelineTemplate getTemplate(String ownerId, String id) {
    return findOwned(ownerId, id);
  }

  /** Publishes the owner's pipeline template draft as an immutable revision. */
  public PipelineTemplateRevision publish(String ownerId, String id) {
    PipelineTemplate template = findOwned(ownerId, id);
    PipelineTemplateRevision revision = template.publish();
    repository.save(template);
    return revision;
  }

  /** Lists the owner's pipeline template revisions in publish order. */
  public List<PipelineTemplateRevision> listRevisions(String ownerId, String id) {
    return findOwned(ownerId, id).getRevisions();
  }

  /** Returns one published revision of the owner's pipeline template. */
  public PipelineTemplateRevision getRevision(String ownerId, String id, String revisionId) {
    return findOwned(ownerId, id)
        .findRevision(parseRevisionId(revisionId))
        .orElseThrow(() -> revisionNotFound(revisionId));
  }

  /** Returns the most recently published revision of the owner's pipeline template. */
  public PipelineTemplateRevision getLatestRevision(String ownerId, String id) {
    return findOwned(ownerId, id)
        .findLatestRevision()
        .orElseThrow(() -> revisionNotFound("latest"));
  }

  /**
   * Enumerates resources that pin this template's published revisions. Dependents are reported by
   * contributors from other modules, such as automation schedules.
   */
  public List<ResourceReference> listReferences(String ownerId, String id) {
    findOwned(ownerId, id);
    return resourceReferenceQuery.list(
        ResourceReferenceQuery.PIPELINE_TEMPLATE, OwnerId.parseKey(ownerId), id);
  }

  private static PipelineTemplateRevisionId parseRevisionId(String revisionId) {
    try {
      return PipelineTemplateRevisionId.parseId(revisionId);
    } catch (IllegalArgumentException invalid) {
      throw revisionNotFound(revisionId);
    }
  }

  private static DomainException revisionNotFound(String revisionId) {
    return DomainException.createNotFoundError(
        "PIPELINE_TEMPLATE_REVISION_NOT_FOUND",
        "Pipeline template revision not found: " + revisionId);
  }

  private PipelineTemplate findOwned(String ownerId, String id) {
    return repository
        .findByIdAndOwnerId(PipelineTemplateId.parseId(id), OwnerId.parseKey(ownerId))
        .orElseThrow(
            () ->
                DomainException.createNotFoundError(
                    "PIPELINE_TEMPLATE_NOT_FOUND", "Pipeline template not found: " + id));
  }

  private void assertNameAvailable(String ownerId, String name, PipelineTemplateId excludeId) {
    String normalized = DomainStrings.normalizeName(name);
    if (repository.existsByOwnerIdAndNameIgnoringId(
        OwnerId.parseKey(ownerId), normalized, excludeId)) {
      throw DomainException.createConflictError(
          "PIPELINE_TEMPLATE_NAME_CONFLICT",
          "Pipeline template name already exists: " + normalized);
    }
  }

  private String findNextAvailableName(String ownerId, String baseName) {
    OwnerId owner = OwnerId.parseKey(ownerId);
    return DomainStrings.copyNameCandidates(baseName, DomainStrings.DEFAULT_NAME_MAX)
        .filter(name -> !repository.existsByOwnerIdAndNameIgnoringId(owner, name, null))
        .findFirst()
        .orElseGet(
            () ->
                DomainStrings.copyName(
                    baseName,
                    PipelineTemplateId.generateId().toString().substring(0, 8),
                    DomainStrings.DEFAULT_NAME_MAX));
  }

  @EventListener
  void handleOwnerErasureRequestedEvent(OwnerErasureRequestedEvent event) {
    repository.deleteAllRevisionsByOwnerId(event.ownerId());
    repository.deleteAllByOwnerId(event.ownerId());
  }

  @EventListener
  void handleGuestLinkedToAccountEvent(GuestLinkedToAccountEvent event) {
    repository.reassignOwnerId(event.fromOwnerId(), event.toOwnerId());
    repository.reassignRevisionOwnerId(event.fromOwnerId(), event.toOwnerId());
  }
}
