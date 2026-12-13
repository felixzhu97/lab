package com.ai.chat.infra.reference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.ai.chat.domain.model.SessionAssembly;
import com.ai.chat.domain.repository.SessionAssemblyRepository;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.domain.model.ResourceReference;
import com.ai.common.service.reference.ResourceReferenceQuery;
import com.ai.pipeline.domain.model.AgentProfile;
import com.ai.pipeline.domain.model.AgentProfileRevision;
import com.ai.pipeline.domain.repository.AgentProfileRepository;
import com.ai.skill.domain.model.Skill;
import com.ai.skill.domain.model.SkillRevision;
import com.ai.skill.domain.repository.SkillRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Session assembly reference contributors")
class SessionAssemblyReferenceContributorTest {

  private static final OwnerId OWNER = OwnerId.parseKey("c:client-1");

  @Mock private SessionAssemblyRepository assemblyRepository;
  @Mock private SkillRepository skillRepository;
  @Mock private AgentProfileRepository agentProfileRepository;

  @Test
  @DisplayName("should report the assemblies that pin any revision of the skill")
  void shouldReportTheAssembliesThatPinAnyRevisionOfTheSkill() {
    Skill skill = Skill.createSkill(OWNER.getValue(), "Style", null, "v1", List.of());
    SkillRevision first = skill.publish();
    SkillRevision second = skill.publish();
    SessionAssembly assembly =
        SessionAssembly.assemble(OWNER, List.of(first.getId().toString()), null);
    when(skillRepository.findByIdAndOwnerId(skill.getId(), OWNER)).thenReturn(Optional.of(skill));
    when(assemblyRepository.findAllByOwnerIdAndSkillRevisionId(
            OWNER.getValue(), first.getId().toString()))
        .thenReturn(List.of(assembly));
    when(assemblyRepository.findAllByOwnerIdAndSkillRevisionId(
            OWNER.getValue(), second.getId().toString()))
        .thenReturn(List.of(assembly));
    SessionAssemblyReferenceContributor contributor =
        new SessionAssemblyReferenceContributor(assemblyRepository, skillRepository);

    assertThat(contributor.resourceType()).isEqualTo(ResourceReferenceQuery.SKILL);
    assertThat(contributor.findReferences(OWNER, skill.getId().toString()))
        .containsExactly(
            ResourceReference.createReference("sessionAssembly", assembly.getId().toString()));
  }

  @Test
  @DisplayName("should report nothing when the skill is not the owner's")
  void shouldReportNothingWhenTheSkillIsNotTheOwners() {
    Skill skill = Skill.createSkill(OWNER.getValue(), "Style", null, "v1", List.of());
    when(skillRepository.findByIdAndOwnerId(skill.getId(), OWNER)).thenReturn(Optional.empty());

    assertThat(
            new SessionAssemblyReferenceContributor(assemblyRepository, skillRepository)
                .findReferences(OWNER, skill.getId().toString()))
        .isEmpty();
  }

  @Test
  @DisplayName("should report the assemblies that pin any revision of the agent profile")
  void shouldReportTheAssembliesThatPinAnyRevisionOfTheAgentProfile() {
    AgentProfile profile =
        AgentProfile.createAgent(
            OWNER.getValue(), "researcher", "Researcher", null, "P", List.of());
    AgentProfileRevision revision = profile.publish();
    SessionAssembly assembly =
        SessionAssembly.assemble(OWNER, List.of(), revision.getId().toString());
    when(agentProfileRepository.findByIdAndOwnerId(profile.getId(), OWNER))
        .thenReturn(Optional.of(profile));
    when(assemblyRepository.findAllByOwnerIdAndAgentProfileRevisionIdIn(
            OWNER, List.of(revision.getId().toString())))
        .thenReturn(List.of(assembly));
    AgentProfileAssemblyReferenceContributor contributor =
        new AgentProfileAssemblyReferenceContributor(assemblyRepository, agentProfileRepository);

    assertThat(contributor.resourceType()).isEqualTo(ResourceReferenceQuery.AGENT_PROFILE);
    assertThat(contributor.findReferences(OWNER, profile.getId().toString()))
        .containsExactly(
            ResourceReference.createReference("sessionAssembly", assembly.getId().toString()));
  }

  @Test
  @DisplayName("should report nothing for an agent profile that was never published")
  void shouldReportNothingForAnAgentProfileThatWasNeverPublished() {
    AgentProfile profile =
        AgentProfile.createAgent(
            OWNER.getValue(), "researcher", "Researcher", null, "P", List.of());
    when(agentProfileRepository.findByIdAndOwnerId(profile.getId(), OWNER))
        .thenReturn(Optional.of(profile));

    assertThat(
            new AgentProfileAssemblyReferenceContributor(assemblyRepository, agentProfileRepository)
                .findReferences(OWNER, profile.getId().toString()))
        .isEmpty();
  }
}
