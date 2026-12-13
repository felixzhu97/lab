package com.ai.skill.domain.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.ai.common.domain.model.OwnerId;
import com.ai.skill.domain.model.Skill;
import com.ai.skill.domain.model.SkillId;
import com.ai.skill.domain.model.SkillRevision;
import com.ai.skill.domain.model.SkillRevisionId;
import com.ai.testsupport.AbstractDataJpaTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class SkillRepositoryTest extends AbstractDataJpaTest {

  private static final OwnerId OWNER = OwnerId.parseKey("c:aaaaaaaa-0000-0000-0000-000000000001");
  private static final OwnerId OTHER = OwnerId.parseKey("c:bbbbbbbb-0000-0000-0000-000000000002");

  @Autowired private SkillRepository repository;

  @Test
  @DisplayName("should reload every field when a skill round trips")
  void shouldReloadEveryFieldWhenASkillRoundTrips() {
    Skill skill = save(OWNER, "Tools", List.of("web_search", "calculator"));
    flushAndClear();

    Skill reloaded = repository.findByIdAndOwnerId(skill.getId(), OWNER).orElseThrow();

    assertThat(reloaded.getName()).isEqualTo("Tools");
    assertThat(reloaded.getDescription()).isEmpty();
    assertThat(reloaded.getInstructions()).isEqualTo("Instructions");
    assertThat(reloaded.getAllowedTools()).containsExactly("web_search", "calculator");
    assertThat(reloaded.isEnabled()).isTrue();
  }

  @Test
  @DisplayName("should hide another owner's skill when finding by id")
  void shouldHideAnotherOwnersSkillWhenFindingById() {
    Skill skill = save(OWNER, "Private", List.of());
    flushAndClear();

    assertThat(repository.findByIdAndOwnerId(skill.getId(), OTHER)).isEmpty();
  }

  @Test
  @DisplayName("should list only the owner's skills by name")
  void shouldListOnlyTheOwnersSkillsByName() {
    save(OWNER, "Beta", List.of());
    save(OWNER, "Alpha", List.of());
    save(OTHER, "Other", List.of());
    flushAndClear();

    assertThat(repository.findAllByOwnerIdOrderByNameAsc(OWNER))
        .extracting(Skill::getName)
        .containsExactly("Alpha", "Beta");
  }

  @Test
  @DisplayName("should match a taken name only within the owner and outside the excluded id")
  void shouldMatchATakenNameOnlyWithinTheOwnerAndOutsideTheExcludedId() {
    final Skill skill = save(OWNER, "Shared", List.of());
    flushAndClear();

    assertThat(repository.existsByOwnerIdAndNameIgnoringId(OWNER, "Shared", null)).isTrue();
    assertThat(repository.existsByOwnerIdAndNameIgnoringId(OTHER, "Shared", null)).isFalse();
    assertThat(repository.existsByOwnerIdAndNameIgnoringId(OWNER, "Shared", skill.getId()))
        .isFalse();
  }

  @Test
  @DisplayName("should delete the skill only for its owner")
  void shouldDeleteTheSkillOnlyForItsOwner() {
    Skill skill = save(OWNER, "Kept", List.of());
    flushAndClear();

    repository.deleteByIdAndOwnerId(skill.getId(), OTHER);
    flushAndClear();
    assertThat(repository.findByIdAndOwnerId(skill.getId(), OWNER)).isPresent();

    repository.deleteByIdAndOwnerId(skill.getId(), OWNER);
    flushAndClear();
    assertThat(repository.findByIdAndOwnerId(skill.getId(), OWNER)).isEmpty();
  }

  @Test
  @DisplayName("should return only the owner's enabled skills among the ids")
  void shouldReturnOnlyTheOwnersEnabledSkillsAmongTheIds() {
    Skill enabled = save(OWNER, "Enabled", List.of());
    Skill disabled = save(OWNER, "Disabled", List.of());
    disabled.disable();
    Skill foreign = save(OTHER, "Foreign", List.of());
    flushAndClear();

    List<SkillId> ids = List.of(enabled.getId(), disabled.getId(), foreign.getId());

    assertThat(repository.findEnabledByOwnerIdAndIds(OWNER, ids))
        .extracting(Skill::getName)
        .containsExactly("Enabled");
    assertThat(repository.findEnabledByOwnerIdAndIds(OWNER, List.of())).isEmpty();
  }

  @Test
  @DisplayName("should find the owner's enabled skills by published revision id")
  void shouldFindTheOwnersEnabledSkillsByPublishedRevisionId() {
    Skill enabled = save(OWNER, "Enabled", List.of());
    final SkillRevision enabledRevision = enabled.publish();
    Skill disabled = save(OWNER, "Disabled", List.of());
    final SkillRevision disabledRevision = disabled.publish();
    disabled.disable();
    Skill foreign = save(OTHER, "Foreign", List.of());
    final SkillRevision foreignRevision = foreign.publish();
    repository.save(enabled);
    repository.save(disabled);
    repository.save(foreign);
    flushAndClear();

    List<SkillRevisionId> ids =
        List.of(enabledRevision.getId(), disabledRevision.getId(), foreignRevision.getId());

    assertThat(repository.findEnabledByOwnerIdAndRevisionIds(OWNER, ids))
        .extracting(Skill::getName)
        .containsExactly("Enabled");
    assertThat(repository.findEnabledByOwnerIdAndRevisionIds(OWNER, List.of())).isEmpty();
  }

  @Test
  @DisplayName("should persist the owner on revisions and move or delete them with the owner")
  void shouldPersistTheOwnerOnRevisionsAndMoveOrDeleteThemWithTheOwner() {
    Skill skill = save(OWNER, "Moved", List.of());
    SkillRevision revision = skill.publish();
    repository.save(skill);
    flushAndClear();
    assertThat(em.find(SkillRevision.class, revision.getId()).getOwnerIdValue())
        .isEqualTo(OWNER.getValue());

    repository.reassignRevisionOwnerId(OWNER, OTHER);
    flushAndClear();
    assertThat(em.find(SkillRevision.class, revision.getId()).getOwnerIdValue())
        .isEqualTo(OTHER.getValue());

    repository.deleteAllRevisionsByOwnerId(OTHER);
    flushAndClear();
    assertThat(em.find(SkillRevision.class, revision.getId())).isNull();
  }

  private Skill save(OwnerId owner, String name, List<String> allowedTools) {
    return repository.save(
        Skill.createSkill(owner.getValue(), name, null, "Instructions", allowedTools));
  }
}
