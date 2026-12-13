package com.ai.pipeline.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AgentProfile")
class AgentProfileTest {

  private static final String OWNER = "c:11111111-1111-1111-1111-111111111111";

  @Test
  @DisplayName("should publish an owner-aware revision that later draft edits never touch")
  void shouldPublishAnOwnerAwareRevisionThatLaterDraftEditsNeverTouch() {
    AgentProfile profile =
        AgentProfile.createAgent(
            OWNER, "researcher", "Researcher", null, "Prompt v1", List.of("a"));

    AgentProfileRevision first = profile.publish();
    profile.updateDraft("Researcher", null, "Prompt v2", List.of("b"));
    AgentProfileRevision second = profile.publish();

    assertThat(first.getOwnerIdValue()).isEqualTo(OWNER);
    assertThat(first.getVersion()).isEqualTo(1);
    assertThat(first.getSystemPrompt()).isEqualTo("Prompt v1");
    assertThat(first.getTools()).containsExactly("a");
    assertThat(second.getVersion()).isEqualTo(2);
    assertThat(profile.findRevision(first.getId())).containsSame(first);
    assertThat(profile.findLatestRevision()).containsSame(second);
  }

  @Test
  @DisplayName("should have no latest revision before the first publish")
  void shouldHaveNoLatestRevisionBeforeTheFirstPublish() {
    AgentProfile profile =
        AgentProfile.createAgent(OWNER, "researcher", "Researcher", null, "Prompt", List.of());

    assertThat(profile.findLatestRevision()).isEmpty();
  }
}
