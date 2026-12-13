package com.ai.common.controller.dto;

import com.ai.common.domain.model.ResourceReference;

/** A single dependency that pins a definition revision (a session assembly, schedule, or run). */
public record ResourceReferenceResponse(String kind, String id) {

  /** Builds a response from a reference. */
  public static ResourceReferenceResponse createResponse(ResourceReference reference) {
    return new ResourceReferenceResponse(reference.kind(), reference.id());
  }
}
