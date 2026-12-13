package com.ai.skill.controller;

import com.ai.account.controller.OwnerContext;
import com.ai.common.controller.dto.ListResourceReferencesResponse;
import com.ai.skill.controller.dto.CreateSkillFromTemplateRequest;
import com.ai.skill.controller.dto.CreateSkillRequest;
import com.ai.skill.controller.dto.SetSkillEnabledRequest;
import com.ai.skill.controller.dto.SkillResponse;
import com.ai.skill.controller.dto.SkillRevisionResponse;
import com.ai.skill.controller.dto.SkillTemplateResponse;
import com.ai.skill.controller.dto.UpdateSkillRequest;
import com.ai.skill.service.SkillService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/skills")
@RequiredArgsConstructor
public class SkillController {

  private final SkillService skillService;
  private final OwnerContext ownerContext;

  /** Lists the owner's skills. */
  @GetMapping
  public List<SkillResponse> listSkills(HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return skillService.listSkills(ownerId).stream().map(SkillResponse::createResponse).toList();
  }

  /** Returns one skill. */
  @GetMapping("/{skillId}")
  public SkillResponse getSkill(@PathVariable String skillId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return SkillResponse.createResponse(skillService.getSkill(ownerId, skillId));
  }

  /** Lists the built-in skill templates. */
  @GetMapping("/templates")
  public List<SkillTemplateResponse> listTemplates(
      @RequestParam(value = "lang", required = false) String lang, HttpServletRequest request) {
    String language = resolveLanguage(lang, request);
    return skillService.listTemplates(language).stream()
        .map(SkillTemplateResponse::createResponse)
        .toList();
  }

  /**
   * Lists the resources that reference the skill's published revisions; call before deleting.
   *
   * @see <a href="https://google.aip.dev/156">AIP-156</a>
   */
  @GetMapping("/{skillId}/references")
  public ListResourceReferencesResponse listReferences(
      @PathVariable String skillId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return ListResourceReferencesResponse.createResponse(
        skillService.listReferences(ownerId, skillId));
  }

  /**
   * Publishes the skill draft as an immutable revision; not idempotent, each call appends one.
   *
   * @see <a href="https://google.aip.dev/136">AIP-136</a>
   */
  @PostMapping("/{skillId}:publish")
  public SkillRevisionResponse publish(@PathVariable String skillId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return SkillRevisionResponse.createResponse(skillService.publish(ownerId, skillId));
  }

  /** Creates a skill. */
  @PostMapping
  public ResponseEntity<SkillResponse> createSkill(
      @Valid @RequestBody CreateSkillRequest body, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            SkillResponse.createResponse(
                skillService.createSkill(
                    ownerId,
                    body.name(),
                    body.description(),
                    body.instructions(),
                    body.allowedTools())));
  }

  /** Creates a skill from a template. */
  @PostMapping("/from-template")
  public ResponseEntity<SkillResponse> createFromTemplate(
      @Valid @RequestBody CreateSkillFromTemplateRequest body,
      @RequestParam(value = "lang", required = false) String lang,
      HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    String language = resolveLanguage(lang, request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            SkillResponse.createResponse(
                skillService.createFromTemplate(ownerId, body.templateId(), language)));
  }

  /** Updates the skill draft; published revisions stay untouched. */
  @PutMapping("/{skillId}")
  public SkillResponse updateSkill(
      @PathVariable String skillId,
      @Valid @RequestBody UpdateSkillRequest body,
      HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return SkillResponse.createResponse(
        skillService.updateSkill(
            ownerId,
            skillId,
            body.name(),
            body.description(),
            body.instructions(),
            body.allowedTools()));
  }

  /** Turns a skill on or off. */
  @PatchMapping("/{skillId}/enabled")
  public SkillResponse setEnabled(
      @PathVariable String skillId,
      @Valid @RequestBody SetSkillEnabledRequest body,
      HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return SkillResponse.createResponse(skillService.setEnabled(ownerId, skillId, body.enabled()));
  }

  /** Deletes a skill. */
  @DeleteMapping("/{skillId}")
  public ResponseEntity<Void> deleteSkill(
      @PathVariable String skillId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    skillService.deleteSkill(ownerId, skillId);
    return ResponseEntity.noContent().build();
  }

  /**
   * Lists the skill's published revisions in publish order.
   *
   * @see <a href="https://google.aip.dev/162">AIP-162</a>
   */
  @GetMapping("/{skillId}/revisions")
  public List<SkillRevisionResponse> listRevisions(
      @PathVariable String skillId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return skillService.listRevisions(ownerId, skillId).stream()
        .map(SkillRevisionResponse::createResponse)
        .toList();
  }

  /**
   * Returns one published revision of the skill.
   *
   * @see <a href="https://google.aip.dev/162">AIP-162</a>
   */
  @GetMapping("/{skillId}/revisions/{revisionId}")
  public SkillRevisionResponse getRevision(
      @PathVariable String skillId, @PathVariable String revisionId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return SkillRevisionResponse.createResponse(
        skillService.getRevision(ownerId, skillId, revisionId));
  }

  /**
   * Returns the most recently published revision of the skill.
   *
   * @see <a href="https://google.aip.dev/162">AIP-162</a>
   */
  @GetMapping("/{skillId}/revisions/latest")
  public SkillRevisionResponse getLatestRevision(
      @PathVariable String skillId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return SkillRevisionResponse.createResponse(skillService.getLatestRevision(ownerId, skillId));
  }

  private static String resolveLanguage(String lang, HttpServletRequest request) {
    if (lang != null && !lang.isBlank()) {
      return lang;
    }
    String acceptLanguage = request.getHeader("Accept-Language");
    if (acceptLanguage == null || acceptLanguage.isBlank()) {
      return Locale.ENGLISH.getLanguage();
    }
    return acceptLanguage;
  }
}
