package com.ai.skill.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ai.common.domain.model.ResourceReference;
import com.ai.skill.domain.model.Skill;
import com.ai.skill.domain.model.SkillRevision;
import com.ai.skill.service.SkillService;
import com.ai.testsupport.AbstractOwnerScopedControllerTest;
import com.ai.testsupport.AnonymousIdRequestPostProcessor;
import com.ai.testsupport.OwnerIdFixtures;
import com.ai.testsupport.SliceWebMvcTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SliceWebMvcTest(controllers = SkillController.class)
@DisplayName("SkillController")
class SkillControllerTest extends AbstractOwnerScopedControllerTest {

  @MockitoBean private SkillService skillService;

  private Skill skill() {
    return Skill.createSkill(
        OwnerIdFixtures.CLIENT_FULL_KEY, "Researcher", "desc", "Be concise", List.of());
  }

  @Test
  @DisplayName("should return the skill when getting by id")
  void shouldReturnTheSkillWhenGettingById() {
    Skill skill = skill();
    when(skillService.getSkill(ownerId(), skill.getId().toString())).thenReturn(skill);

    assertThat(
            mvc.get()
                .uri("/api/skills/{id}", skill.getId().toString())
                .with(AnonymousIdRequestPostProcessor.withClientId(ownerId())))
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$.name")
        .asString()
        .isEqualTo("Researcher");
  }

  @Test
  @DisplayName("should serve the latest revision instead of treating latest as a revision id")
  void shouldServeTheLatestRevisionInsteadOfTreatingLatestAsARevisionId() {
    Skill skill = skill();
    SkillRevision revision = skill.publish();
    when(skillService.getLatestRevision(ownerId(), skill.getId().toString())).thenReturn(revision);

    assertThat(
            mvc.get()
                .uri("/api/skills/{id}/revisions/latest", skill.getId().toString())
                .with(AnonymousIdRequestPostProcessor.withClientId(ownerId())))
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$.version")
        .isEqualTo(1);
    verify(skillService).getLatestRevision(ownerId(), skill.getId().toString());
  }

  @Test
  @DisplayName("should return one revision when getting by revision id")
  void shouldReturnOneRevisionWhenGettingByRevisionId() {
    Skill skill = skill();
    SkillRevision revision = skill.publish();
    String skillId = skill.getId().toString();
    String revisionId = revision.getId().toString();
    when(skillService.getRevision(ownerId(), skillId, revisionId)).thenReturn(revision);

    assertThat(
            mvc.get()
                .uri("/api/skills/{id}/revisions/{revisionId}", skillId, revisionId)
                .with(AnonymousIdRequestPostProcessor.withClientId(ownerId())))
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$.id")
        .asString()
        .isEqualTo(revisionId);
  }

  @Test
  @DisplayName("should list references that pin the skill")
  void shouldListReferencesThatPinTheSkill() {
    Skill skill = skill();
    String skillId = skill.getId().toString();
    when(skillService.listReferences(ownerId(), skillId))
        .thenReturn(List.of(ResourceReference.createReference("sessionAssembly", "a-1")));

    assertThat(
            mvc.get()
                .uri("/api/skills/{id}/references", skillId)
                .with(AnonymousIdRequestPostProcessor.withClientId(ownerId())))
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$.references[0].kind")
        .asString()
        .isEqualTo("sessionAssembly");
  }
}
