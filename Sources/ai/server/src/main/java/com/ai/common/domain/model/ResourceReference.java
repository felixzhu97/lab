package com.ai.common.domain.model;

/**
 * A dependent that pins a published revision of a definition (a session assembly, schedule or
 * run).
 *
 * @param kind kind of the dependent, such as {@code sessionAssembly} or {@code automationSchedule}
 * @param id id of the dependent
 */
public record ResourceReference(String kind, String id) {

  /** Creates a reference of the given kind and id. */
  public static ResourceReference createReference(String kind, String id) {
    return new ResourceReference(kind, id);
  }
}
