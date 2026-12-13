package com.ai.pipeline.domain.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.ai.common.domain.model.OwnerId;
import com.ai.pipeline.domain.model.AgentProfile;
import com.ai.pipeline.domain.model.AgentProfileRevision;
import com.ai.testsupport.AbstractDataJpaTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class AgentProfileRepositoryTest extends AbstractDataJpaTest {

  private static final OwnerId OWNER = OwnerId.parseKey("c:66666666-6666-6666-6666-666666666666");
  private static final OwnerId OTHER = OwnerId.parseKey("c:77777777-7777-7777-7777-777777777777");

  @Autowired private AgentProfileRepository repository;

  @Test
  @DisplayName("should reload every field when an agent profile round trips")
  void shouldReloadEveryFieldWhenAAgentProfileRoundTrips() {
    AgentProfile agent = save(OWNER, "researcher", "Research Agent", List.of("draft", "edit"));
    flushAndClear();

    AgentProfile reloaded = repository.findByIdAndOwnerId(agent.getId(), OWNER).orElseThrow();

    assertThat(reloaded.getAgentType()).isEqualTo("researcher");
    assertThat(reloaded.getName()).isEqualTo("Research Agent");
    assertThat(reloaded.getTools()).containsExactly("draft", "edit");
    assertThat(reloaded.isEnabled()).isTrue();
    assertThat(repository.findByIdAndOwnerId(agent.getId(), OTHER)).isEmpty();
  }

  @Test
  @DisplayName("should list the owner's agents by name and the enabled ones separately")
  void shouldListTheOwnersAgentsByNameAndTheEnabledOnesSeparately() {
    save(OWNER, "beta", "Beta Agent", List.of());
    save(OWNER, "alpha", "Alpha Agent", List.of()).disable();
    save(OTHER, "gamma", "Gamma Agent", List.of());
    flushAndClear();

    assertThat(repository.findAllByOwnerIdOrderByNameAsc(OWNER))
        .extracting(AgentProfile::getName)
        .containsExactly("Alpha Agent", "Beta Agent");
    assertThat(repository.findAllByOwnerIdAndEnabledTrueOrderByNameAsc(OWNER))
        .extracting(AgentProfile::getName)
        .containsExactly("Beta Agent");
  }

  @Test
  @DisplayName("should match a taken type key only within the owner and outside the excluded id")
  void shouldMatchATakenAgentTypeOnlyWithinTheOwnerAndOutsideTheExcludedId() {
    final AgentProfile agent = save(OWNER, "writer", "Writer", List.of());
    flushAndClear();

    assertThat(repository.existsByOwnerIdAndAgentTypeIgnoringId(OWNER, "writer", null)).isTrue();
    assertThat(repository.existsByOwnerIdAndAgentTypeIgnoringId(OTHER, "writer", null)).isFalse();
    assertThat(repository.existsByOwnerIdAndAgentTypeIgnoringId(OWNER, "writer", agent.getId()))
        .isFalse();
  }

  @Test
  @DisplayName("should persist the owner on revisions and move or delete them with the owner")
  void shouldPersistTheOwnerOnRevisionsAndMoveOrDeleteThemWithTheOwner() {
    AgentProfile agent = save(OWNER, "mover", "Mover", List.of());
    AgentProfileRevision revision = agent.publish();
    repository.save(agent);
    flushAndClear();
    assertThat(em.find(AgentProfileRevision.class, revision.getId()).getOwnerIdValue())
        .isEqualTo(OWNER.getValue());

    repository.reassignRevisionOwnerId(OWNER, OTHER);
    flushAndClear();
    assertThat(em.find(AgentProfileRevision.class, revision.getId()).getOwnerIdValue())
        .isEqualTo(OTHER.getValue());

    repository.deleteAllRevisionsByOwnerId(OTHER);
    flushAndClear();
    assertThat(em.find(AgentProfileRevision.class, revision.getId())).isNull();
  }

  private AgentProfile save(OwnerId owner, String agentType, String name, List<String> tools) {
    return repository.save(
        AgentProfile.createAgent(
            owner.getValue(), agentType, name, "Description", "Prompt", tools));
  }
}
