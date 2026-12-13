package com.ai.skill.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Skill")
class SkillTest {

  @Test
  @DisplayName("should create enabled skill when create called")
  void shouldCreateEnabledSkillWhenCreateCalled() {
    Skill skill =
        Skill.createSkill(
            "c:client-1", "Brief Style", "Short answers", "Be concise.", List.of("Read"));

    assertThat(skill.getId()).isNotNull();
    assertThat(skill.getOwnerIdValue()).isEqualTo("c:client-1");
    assertThat(skill.getName()).isEqualTo("Brief Style");
    assertThat(skill.getDescription()).isEqualTo("Short answers");
    assertThat(skill.getInstructions()).isEqualTo("Be concise.");
    assertThat(skill.getAllowedTools()).containsExactly("Read");
    assertThat(skill.isEnabled()).isTrue();
    assertThat(skill.getCreatedAt()).isNotNull();
    assertThat(skill.getUpdatedAt()).isEqualTo(skill.getCreatedAt());
  }

  @Test
  @DisplayName("should update fields when update called")
  void shouldUpdateFieldsWhenUpdateCalled() {
    Skill skill = Skill.createSkill("c:client-1", "Old", "Old desc", "Old instructions", List.of());
    final Instant beforeUpdate = skill.getUpdatedAt();

    skill.updateDraft("New", "New desc", "New instructions", List.of("Search"));

    assertThat(skill.getName()).isEqualTo("New");
    assertThat(skill.getDescription()).isEqualTo("New desc");
    assertThat(skill.getInstructions()).isEqualTo("New instructions");
    assertThat(skill.getAllowedTools()).containsExactly("Search");
    assertThat(skill.getUpdatedAt()).isAfterOrEqualTo(beforeUpdate);
  }

  @Test
  @DisplayName("should disable skill when disable called")
  void shouldDisableSkillWhenDisableCalled() {
    Skill skill = Skill.createSkill("c:client-1", "Name", "", "Instructions", List.of());

    skill.disable();

    assertThat(skill.isEnabled()).isFalse();
  }

  @Test
  @DisplayName("should throw when name blank")
  void shouldThrowWhenNameBlank() {
    assertThatThrownBy(() -> Skill.createSkill("c:client-1", "  ", "", "Instructions", List.of()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("name");
  }

  @Test
  @DisplayName("should publish an owner-aware revision that later draft edits never touch")
  void shouldPublishAnOwnerAwareRevisionThatLaterDraftEditsNeverTouch() {
    Skill skill = Skill.createSkill("c:client-1", "Name", "", "v1", List.of("Read"));

    SkillRevision first = skill.publish();
    skill.updateDraft("Name", "", "v2", List.of("Write"));
    SkillRevision second = skill.publish();

    assertThat(first.getOwnerIdValue()).isEqualTo("c:client-1");
    assertThat(first.getVersion()).isEqualTo(1);
    assertThat(first.getInstructions()).isEqualTo("v1");
    assertThat(first.getAllowedTools()).containsExactly("Read");
    assertThat(second.getVersion()).isEqualTo(2);
    assertThat(skill.findRevision(first.getId())).containsSame(first);
    assertThat(skill.findLatestRevision()).containsSame(second);
    assertThat(skill.getRevisions()).containsExactly(first, second);
  }

  @Test
  @DisplayName("should render the prompt section from the revision instructions")
  void shouldRenderThePromptSectionFromTheRevisionInstructions() {
    Skill skill = Skill.createSkill("c:client-1", "Name", "Desc", "v1", List.of());
    SkillRevision revision = skill.publish();
    skill.updateDraft("Name", "Desc", "v2", List.of());

    assertThat(skill.buildPromptSection(revision)).contains("### Name").contains("v1");
    assertThat(skill.buildPromptSection(revision)).doesNotContain("v2");
    assertThat(Skill.createSkill("c:client-1", "N", "", "x", List.of()).findLatestRevision())
        .isEmpty();
  }
}
