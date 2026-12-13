package com.ai.chat.domain.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.ai.chat.domain.model.SessionAssembly;
import com.ai.common.domain.model.OwnerId;
import com.ai.testsupport.AbstractDataJpaTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class SessionAssemblyRepositoryTest extends AbstractDataJpaTest {

  private static final OwnerId OWNER = OwnerId.parseKey("c:88888888-8888-8888-8888-888888888888");
  private static final OwnerId OTHER = OwnerId.parseKey("c:99999999-9999-9999-9999-999999999999");
  private static final String SKILL_REVISION = "aaaaaaaa-0000-0000-0000-000000000001";
  private static final String AGENT_REVISION = "bbbbbbbb-0000-0000-0000-000000000002";

  @Autowired private SessionAssemblyRepository repository;

  @Test
  @DisplayName("should find only the owner's assembly by id")
  void shouldFindOnlyTheOwnersAssemblyById() {
    final SessionAssembly assembly =
        repository.save(SessionAssembly.assemble(OWNER, List.of(), null));
    flushAndClear();

    assertThat(repository.findByIdAndOwnerId(assembly.getId(), OWNER)).isPresent();
    assertThat(repository.findByIdAndOwnerId(assembly.getId(), OTHER)).isEmpty();
  }

  @Test
  @DisplayName("should find the owner's assemblies that pin a skill revision")
  void shouldFindTheOwnersAssembliesThatPinASkillRevision() {
    final SessionAssembly mine =
        repository.save(SessionAssembly.assemble(OWNER, List.of(SKILL_REVISION), null));
    repository.save(SessionAssembly.assemble(OTHER, List.of(SKILL_REVISION), null));
    repository.save(SessionAssembly.assemble(OWNER, List.of(), null));
    flushAndClear();

    assertThat(repository.findAllByOwnerIdAndSkillRevisionId(OWNER.getValue(), SKILL_REVISION))
        .extracting(SessionAssembly::getId)
        .containsExactly(mine.getId());
  }

  @Test
  @DisplayName("should find the owner's assemblies that pin an agent profile revision")
  void shouldFindTheOwnersAssembliesThatPinAnAgentProfileRevision() {
    final SessionAssembly mine =
        repository.save(SessionAssembly.assemble(OWNER, List.of(), AGENT_REVISION));
    repository.save(SessionAssembly.assemble(OTHER, List.of(), AGENT_REVISION));
    flushAndClear();

    assertThat(
            repository.findAllByOwnerIdAndAgentProfileRevisionIdIn(OWNER, List.of(AGENT_REVISION)))
        .extracting(SessionAssembly::getId)
        .containsExactly(mine.getId());
  }

  @Test
  @DisplayName("should move or delete every assembly of an owner")
  void shouldMoveOrDeleteEveryAssemblyOfAnOwner() {
    final SessionAssembly assembly =
        repository.save(SessionAssembly.assemble(OWNER, List.of(), null));
    flushAndClear();

    repository.reassignOwnerId(OWNER, OTHER);
    flushAndClear();
    assertThat(repository.findByIdAndOwnerId(assembly.getId(), OTHER)).isPresent();

    repository.deleteAllByOwnerId(OTHER);
    flushAndClear();
    assertThat(repository.findByIdAndOwnerId(assembly.getId(), OTHER)).isEmpty();
  }
}
