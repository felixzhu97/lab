package com.ai.chat.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ai.common.domain.model.OwnerId;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SessionAssembly")
class SessionAssemblyTest {

  private static final OwnerId OWNER = OwnerId.parseKey("c:client-1");

  @Test
  @DisplayName("should pin the revision ids under the owner when assembled")
  void shouldPinTheRevisionIdsUnderTheOwnerWhenAssembled() {
    SessionAssembly assembly =
        SessionAssembly.assemble(OWNER, List.of("rev-1", "rev-2"), "agent-1");

    assertThat(assembly.getOwnerIdValue()).isEqualTo("c:client-1");
    assertThat(assembly.getSkillRevisionIds()).containsExactly("rev-1", "rev-2");
    assertThat(assembly.getAgentProfileRevisionId()).isEqualTo("agent-1");
    assertThat(assembly.getId()).isNotNull();
  }

  @Test
  @DisplayName("should reject an assembly without an owner")
  void shouldRejectAnAssemblyWithoutAnOwner() {
    assertThatThrownBy(() -> SessionAssembly.assemble(null, List.of(), null))
        .isInstanceOf(NullPointerException.class);
  }
}
