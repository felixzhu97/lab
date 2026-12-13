package com.ai.pipeline.controller;

import com.ai.account.controller.OwnerContext;
import com.ai.common.controller.dto.ListResourceReferencesResponse;
import com.ai.pipeline.controller.dto.BuiltinPipelineTemplateResponse;
import com.ai.pipeline.controller.dto.CreatePipelineTemplateFromDefinitionRequest;
import com.ai.pipeline.controller.dto.CreatePipelineTemplateRequest;
import com.ai.pipeline.controller.dto.PipelineTemplateResponse;
import com.ai.pipeline.controller.dto.PipelineTemplateRevisionResponse;
import com.ai.pipeline.controller.dto.SetPipelineTemplateEnabledRequest;
import com.ai.pipeline.controller.dto.UpdatePipelineTemplateRequest;
import com.ai.pipeline.service.PipelineTemplateService;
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
@RequestMapping("/api/pipelines")
@RequiredArgsConstructor
public class PipelineTemplateController {

  private final PipelineTemplateService pipelineTemplateService;
  private final OwnerContext ownerContext;

  /** Lists the owner's saved pipelines. */
  @GetMapping("/templates")
  public List<PipelineTemplateResponse> listLibrary(HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return pipelineTemplateService.listLibrary(ownerId).stream()
        .map(PipelineTemplateResponse::createResponse)
        .toList();
  }

  /** Returns one saved pipeline. */
  @GetMapping("/templates/{pipelineTemplateId}")
  public PipelineTemplateResponse getTemplate(
      @PathVariable String pipelineTemplateId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return PipelineTemplateResponse.createResponse(
        pipelineTemplateService.getTemplate(ownerId, pipelineTemplateId));
  }

  /** Lists the built-in pipeline templates. */
  @GetMapping("/template-definitions")
  public List<BuiltinPipelineTemplateResponse> listTemplates(
      @RequestParam(value = "lang", required = false) String lang, HttpServletRequest request) {
    String language = resolveLanguage(lang, request);
    return pipelineTemplateService.listTemplates(language).stream()
        .map(BuiltinPipelineTemplateResponse::createResponse)
        .toList();
  }

  /**
   * Lists the resources that reference the pipeline's published revisions; call before deleting.
   *
   * @see <a href="https://google.aip.dev/156">AIP-156</a>
   */
  @GetMapping("/templates/{pipelineTemplateId}/references")
  public ListResourceReferencesResponse listReferences(
      @PathVariable String pipelineTemplateId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return ListResourceReferencesResponse.createResponse(
        pipelineTemplateService.listReferences(ownerId, pipelineTemplateId));
  }

  /**
   * Publishes the pipeline template draft as an immutable revision; not idempotent, each call
   * appends one.
   *
   * @see <a href="https://google.aip.dev/136">AIP-136</a>
   */
  @PostMapping("/templates/{pipelineTemplateId}:publish")
  public PipelineTemplateRevisionResponse publish(
      @PathVariable String pipelineTemplateId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return PipelineTemplateRevisionResponse.createResponse(
        pipelineTemplateService.publish(ownerId, pipelineTemplateId));
  }

  /** Saves a copy of a built-in template. */
  @PostMapping("/templates/from-template")
  public ResponseEntity<PipelineTemplateResponse> createFromTemplate(
      @Valid @RequestBody CreatePipelineTemplateFromDefinitionRequest body,
      @RequestParam(value = "lang", required = false) String lang,
      HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    String language = resolveLanguage(lang, request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            PipelineTemplateResponse.createResponse(
                pipelineTemplateService.createFromTemplate(ownerId, body.templateId(), language)));
  }

  /** Saves a new pipeline. */
  @PostMapping("/templates")
  public ResponseEntity<PipelineTemplateResponse> createTemplate(
      @Valid @RequestBody CreatePipelineTemplateRequest body, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            PipelineTemplateResponse.createResponse(
                pipelineTemplateService.createTemplate(
                    ownerId,
                    body.name(),
                    body.description(),
                    body.agentTypes(),
                    body.topic(),
                    body.brief(),
                    null)));
  }

  /** Updates the pipeline draft; published revisions stay untouched. */
  @PutMapping("/templates/{pipelineTemplateId}")
  public PipelineTemplateResponse updateTemplate(
      @PathVariable String pipelineTemplateId,
      @Valid @RequestBody UpdatePipelineTemplateRequest body,
      HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return PipelineTemplateResponse.createResponse(
        pipelineTemplateService.updateTemplate(
            ownerId,
            pipelineTemplateId,
            body.name(),
            body.description(),
            body.agentTypes(),
            body.topic(),
            body.brief()));
  }

  /** Turns a saved pipeline on or off. */
  @PatchMapping("/templates/{pipelineTemplateId}/enabled")
  public PipelineTemplateResponse setEnabled(
      @PathVariable String pipelineTemplateId,
      @Valid @RequestBody SetPipelineTemplateEnabledRequest body,
      HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return PipelineTemplateResponse.createResponse(
        pipelineTemplateService.setEnabled(ownerId, pipelineTemplateId, body.enabled()));
  }

  /** Deletes a saved pipeline. */
  @DeleteMapping("/templates/{pipelineTemplateId}")
  public ResponseEntity<Void> deleteTemplate(
      @PathVariable String pipelineTemplateId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    pipelineTemplateService.deleteTemplate(ownerId, pipelineTemplateId);
    return ResponseEntity.noContent().build();
  }

  /**
   * Lists the pipeline template's published revisions in publish order.
   *
   * @see <a href="https://google.aip.dev/162">AIP-162</a>
   */
  @GetMapping("/templates/{pipelineTemplateId}/revisions")
  public List<PipelineTemplateRevisionResponse> listRevisions(
      @PathVariable String pipelineTemplateId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return pipelineTemplateService.listRevisions(ownerId, pipelineTemplateId).stream()
        .map(PipelineTemplateRevisionResponse::createResponse)
        .toList();
  }

  /**
   * Returns one published revision of the pipeline template.
   *
   * @see <a href="https://google.aip.dev/162">AIP-162</a>
   */
  @GetMapping("/templates/{pipelineTemplateId}/revisions/{revisionId}")
  public PipelineTemplateRevisionResponse getRevision(
      @PathVariable String pipelineTemplateId,
      @PathVariable String revisionId,
      HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return PipelineTemplateRevisionResponse.createResponse(
        pipelineTemplateService.getRevision(ownerId, pipelineTemplateId, revisionId));
  }

  /**
   * Returns the most recently published revision of the pipeline template.
   *
   * @see <a href="https://google.aip.dev/162">AIP-162</a>
   */
  @GetMapping("/templates/{pipelineTemplateId}/revisions/latest")
  public PipelineTemplateRevisionResponse getLatestRevision(
      @PathVariable String pipelineTemplateId, HttpServletRequest request) {
    String ownerId = ownerContext.requireValue(request);
    return PipelineTemplateRevisionResponse.createResponse(
        pipelineTemplateService.getLatestRevision(ownerId, pipelineTemplateId));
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
