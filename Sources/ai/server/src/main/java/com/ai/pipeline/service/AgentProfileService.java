package com.ai.pipeline.service;

import com.ai.account.domain.event.GuestLinkedToAccountEvent;
import com.ai.account.domain.event.OwnerErasureRequestedEvent;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.service.reference.ResourceReferenceQuery;
import com.ai.pipeline.domain.model.AgentProfile;
import com.ai.pipeline.domain.model.AgentProfileId;
import com.ai.pipeline.domain.model.AgentProfileRevision;
import com.ai.pipeline.domain.model.AgentProfileRevisionId;
import com.ai.pipeline.domain.repository.AgentProfileRepository;
import com.lab.errors.DomainException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Manages a client's agent profile library, enforcing unique type keys per client. */
@Service
@Transactional
@RequiredArgsConstructor
public class AgentProfileService {

  private final AgentProfileRepository repository;
  private final ResourceReferenceQuery resourceReferenceQuery;

  /** Lists the owner's agent profiles. */
  public List<AgentProfile> listLibrary(String ownerId) {
    return repository.findAllByOwnerIdOrderByNameAsc(OwnerId.parseKey(ownerId));
  }

  /** Saves a new agent definition in the owner's library. */
  public AgentProfile createAgent(
      String ownerId,
      String agentType,
      String name,
      String description,
      String systemPrompt,
      List<String> tools) {
    AgentProfile agent =
        AgentProfile.createAgent(ownerId, agentType, name, description, systemPrompt, tools);
    assertTypeAvailable(ownerId, agent.getAgentType(), null);
    return repository.save(agent);
  }

  /** Updates the owner's agent profile. */
  public AgentProfile updateAgent(
      String ownerId,
      String id,
      String name,
      String description,
      String systemPrompt,
      List<String> tools) {
    AgentProfile agent = findOwned(ownerId, id);
    agent.updateDraft(name, description, systemPrompt, tools);
    return repository.save(agent);
  }

  /** Enables or disables the owner's agent profile. */
  public AgentProfile setEnabled(String ownerId, String id, boolean enabled) {
    AgentProfile agent = findOwned(ownerId, id);
    agent.updateEnabledState(enabled);
    return repository.save(agent);
  }

  /** Deletes the owner's agent profile. */
  public void deleteAgent(String ownerId, String id) {
    findOwned(ownerId, id);
    repository.deleteByIdAndOwnerId(AgentProfileId.parseId(id), OwnerId.parseKey(ownerId));
  }

  /** Publishes the owner's agent profile draft as an immutable revision. */
  public AgentProfileRevision publish(String ownerId, String id) {
    AgentProfile agent = findOwned(ownerId, id);
    AgentProfileRevision revision = agent.publish();
    repository.save(agent);
    return revision;
  }

  /** Lists the owner's agent profile revisions in publish order. */
  public List<AgentProfileRevision> listRevisions(String ownerId, String id) {
    return findOwned(ownerId, id).getRevisions();
  }

  /** Returns the owner's agent profile. */
  public AgentProfile getAgent(String ownerId, String id) {
    return findOwned(ownerId, id);
  }

  /** Returns one published revision of the owner's agent profile. */
  public AgentProfileRevision getRevision(String ownerId, String id, String revisionId) {
    return findOwned(ownerId, id)
        .findRevision(parseRevisionId(revisionId))
        .orElseThrow(() -> revisionNotFound(revisionId));
  }

  /** Returns the most recently published revision of the owner's agent profile. */
  public AgentProfileRevision getLatestRevision(String ownerId, String id) {
    return findOwned(ownerId, id)
        .findLatestRevision()
        .orElseThrow(() -> revisionNotFound("latest"));
  }

  /**
   * Enumerates resources that pin this profile's published revisions. Dependents are reported by
   * contributors from other modules, such as session assemblies.
   */
  public List<ResourceReference> listReferences(String ownerId, String id) {
    findOwned(ownerId, id);
    return resourceReferenceQuery.list(
        ResourceReferenceQuery.AGENT_PROFILE, OwnerId.parseKey(ownerId), id);
  }

  private static AgentProfileRevisionId parseRevisionId(String revisionId) {
    try {
      return AgentProfileRevisionId.parseId(revisionId);
    } catch (IllegalArgumentException invalid) {
      throw revisionNotFound(revisionId);
    }
  }

  private static DomainException revisionNotFound(String revisionId) {
    return DomainException.createNotFoundError(
        "AGENT_PROFILE_REVISION_NOT_FOUND", "Agent profile revision not found: " + revisionId);
  }

  private AgentProfile findOwned(String ownerId, String id) {
    return repository
        .findByIdAndOwnerId(AgentProfileId.parseId(id), OwnerId.parseKey(ownerId))
        .orElseThrow(
            () ->
                DomainException.createNotFoundError(
                    "SAVED_AGENT_NOT_FOUND", "Agent profile not found: " + id));
  }

  private void assertTypeAvailable(String ownerId, String agentType, AgentProfileId excludeId) {
    if (repository.existsByOwnerIdAndAgentTypeIgnoringId(
        OwnerId.parseKey(ownerId), agentType, excludeId)) {
      throw DomainException.createConflictError(
          "SAVED_AGENT_TYPE_CONFLICT", "Agent type key already exists: " + agentType);
    }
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
