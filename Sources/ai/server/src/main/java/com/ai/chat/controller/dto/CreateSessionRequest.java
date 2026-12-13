package com.ai.chat.controller.dto;

import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Create session request DTO.
 *
 * @param title optional session title
 * @param assemblyId optional pinned assembly id
 * @param skillRevisionIds optional skill revision ids to assemble a new assembly from
 */
public record CreateSessionRequest(
    @Size(max = 100, message = "Title cannot exceed 100 characters") String title,
    @Size(max = 64) String assemblyId,
    @Size(max = 20) List<String> skillRevisionIds) {

  /** Factory for a create-session request with the given title. */
  public static CreateSessionRequest createRequest(String title) {
    return new CreateSessionRequest(title, null, null);
  }
}
