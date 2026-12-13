package com.ai.pipeline.controller;

import com.ai.account.controller.OwnerContext;
import com.ai.common.controller.dto.ListResourceReferencesResponse;
import com.ai.pipeline.controller.dto.AgentProfileResponse;
import com.ai.pipeline.controller.dto.AgentProfileRevisionResponse;
import com.ai.pipeline.controller.dto.CreateAgentProfileRequest;
import com.ai.pipeline.controller.dto.SetAgentProfileEnabledRequest;
import com.ai.pipeline.controller.dto.UpdateAgentProfileRequest;
import com.ai.pipeline.service.AgentProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pipelines/agents")
@RequiredArgsConstructor
public class AgentProfileController {

  private final AgentProfileService agentProfileService;
  private final OwnerContext ownerContext;

  /** Lists the owner's agent profiles. */
  @GetMapping
  public List<AgentProfileResponse> listLibrary(HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return agentProfileService.listLibrary(ownerId).stream()
        .map(AgentProfileResponse::createResponse)
        .toList();
  }

  /** Returns one agent profile. */
  @GetMapping("/{agentProfileId}")
  public AgentProfileResponse getAgent(
      @PathVariable String agentProfileId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return AgentProfileResponse.createResponse(
        agentProfileService.getAgent(ownerId, agentProfileId));
  }

  /**
   * Lists the resources that reference the agent profile's published revisions; call before
   * deleting.
   *
   * @see <a href="https://google.aip.dev/156">AIP-156</a>
   */
  @GetMapping("/{agentProfileId}/references")
  public ListResourceReferencesResponse listReferences(
      @PathVariable String agentProfileId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return ListResourceReferencesResponse.createResponse(
        agentProfileService.listReferences(ownerId, agentProfileId));
  }

  /**
   * Publishes the agent profile draft as an immutable revision; not idempotent, each call appends
   * one.
   *
   * @see <a href="https://google.aip.dev/136">AIP-136</a>
   */
  @PostMapping("/{agentProfileId}:publish")
  public AgentProfileRevisionResponse publish(
      @PathVariable String agentProfileId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return AgentProfileRevisionResponse.createResponse(
        agentProfileService.publish(ownerId, agentProfileId));
  }

  /** Creates an agent profile. */
  @PostMapping
  public ResponseEntity<AgentProfileResponse> createAgent(
      @Valid @RequestBody CreateAgentProfileRequest body, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            AgentProfileResponse.createResponse(
                agentProfileService.createAgent(
                    ownerId,
                    body.agentType(),
                    body.name(),
                    body.description(),
                    body.systemPrompt(),
                    body.tools())));
  }

  /** Updates the agent profile draft; published revisions stay untouched. */
  @PutMapping("/{agentProfileId}")
  public AgentProfileResponse updateAgent(
      @PathVariable String agentProfileId,
      @Valid @RequestBody UpdateAgentProfileRequest body,
      HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return AgentProfileResponse.createResponse(
        agentProfileService.updateAgent(
            ownerId,
            agentProfileId,
            body.name(),
            body.description(),
            body.systemPrompt(),
            body.tools()));
  }

  /** Turns an agent profile on or off. */
  @PatchMapping("/{agentProfileId}/enabled")
  public AgentProfileResponse setEnabled(
      @PathVariable String agentProfileId,
      @Valid @RequestBody SetAgentProfileEnabledRequest body,
      HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return AgentProfileResponse.createResponse(
        agentProfileService.setEnabled(ownerId, agentProfileId, body.enabled()));
  }

  /** Deletes an agent profile. */
  @DeleteMapping("/{agentProfileId}")
  public ResponseEntity<Void> deleteAgent(
      @PathVariable String agentProfileId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    agentProfileService.deleteAgent(ownerId, agentProfileId);
    return ResponseEntity.noContent().build();
  }

  /**
   * Lists the agent profile's published revisions in publish order.
   *
   * @see <a href="https://google.aip.dev/162">AIP-162</a>
   */
  @GetMapping("/{agentProfileId}/revisions")
  public List<AgentProfileRevisionResponse> listRevisions(
      @PathVariable String agentProfileId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return agentProfileService.listRevisions(ownerId, agentProfileId).stream()
        .map(AgentProfileRevisionResponse::createResponse)
        .toList();
  }

  /**
   * Returns one published revision of the agent profile.
   *
   * @see <a href="https://google.aip.dev/162">AIP-162</a>
   */
  @GetMapping("/{agentProfileId}/revisions/{revisionId}")
  public AgentProfileRevisionResponse getRevision(
      @PathVariable String agentProfileId,
      @PathVariable String revisionId,
      HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return AgentProfileRevisionResponse.createResponse(
        agentProfileService.getRevision(ownerId, agentProfileId, revisionId));
  }

  /**
   * Returns the most recently published revision of the agent profile.
   *
   * @see <a href="https://google.aip.dev/162">AIP-162</a>
   */
  @GetMapping("/{agentProfileId}/revisions/latest")
  public AgentProfileRevisionResponse getLatestRevision(
      @PathVariable String agentProfileId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return AgentProfileRevisionResponse.createResponse(
        agentProfileService.getLatestRevision(ownerId, agentProfileId));
  }
}
