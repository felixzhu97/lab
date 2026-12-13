package com.ai.common.controller.dto;

import com.ai.common.domain.model.ResourceReference;
import java.util.List;

/** Response listing the resources that reference a definition's published revisions. */
public record ListResourceReferencesResponse(List<ResourceReferenceResponse> references) {

  /** Builds a response from the references. */
  public static ListResourceReferencesResponse createResponse(List<ResourceReference> references) {
    return new ListResourceReferencesResponse(
        references.stream().map(ResourceReferenceResponse::createResponse).toList());
  }
}
