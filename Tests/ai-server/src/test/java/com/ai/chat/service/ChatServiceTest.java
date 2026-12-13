package com.ai.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ai.chat.domain.event.ChatSessionsErasedEvent;
import com.ai.chat.domain.model.ChatMessage;
import com.ai.chat.domain.model.ChatSession;
import com.ai.chat.domain.model.ChatSessionId;
import com.ai.chat.domain.model.ContentHash;
import com.ai.chat.domain.model.SessionAssembly;
import com.ai.chat.domain.model.SessionTitle;
import com.ai.chat.domain.model.WebSource;
import com.ai.chat.domain.repository.ChatSessionRepository;
import com.ai.chat.domain.repository.ChatWebSourcesRepository;
import com.ai.chat.domain.repository.ConversationMemoryRepository;
import com.ai.chat.domain.repository.SessionAssemblyRepository;
import com.ai.common.domain.model.OwnerId;
import com.ai.common.infra.prompt.PromptTemplates;
import com.ai.common.service.llm.ChatClientProvider;
import com.lab.errors.DomainException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.retry.support.RetryTemplate;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChatService")
class ChatServiceTest {

  private static final String CLIENT_A = "c:11111111-1111-1111-1111-111111111111";
  private static final OwnerId OWNER_A = OwnerId.parseKey(CLIENT_A);
  private static final String CLIENT_B = "c:22222222-2222-2222-2222-222222222222";
  private static final OwnerId OWNER_B = OwnerId.parseKey(CLIENT_B);

  @Mock private ChatClientProvider chatClientProvider;

  @Mock private ChatSessionRepository repository;

  @Mock private SessionAssemblyRepository sessionAssemblyRepository;

  @Mock private ChatMemory chatMemory;

  @Mock private ConversationMemoryRepository conversationMemoryRepository;

  @Mock private SessionTitleGenerator sessionTitleGenerator;

  @Mock private ChatWebSourcesRepository chatWebSourcesRepository;

  @Mock private ApplicationEventPublisher eventPublisher;

  private ChatService useCase;
  private RetryTemplate retryTemplate;

  @BeforeEach
  void setUp() {
    retryTemplate = RetryTemplate.builder().maxAttempts(1).build();

    useCase =
        new ChatService(
            chatClientProvider,
            repository,
            sessionAssemblyRepository,
            retryTemplate,
            chatMemory,
            conversationMemoryRepository,
            sessionTitleGenerator,
            chatWebSourcesRepository,
            new PromptTemplates(),
            eventPublisher,
            new ChatSessionEraser(
                repository,
                conversationMemoryRepository,
                chatWebSourcesRepository,
                eventPublisher));
  }

  @Test
  @DisplayName("should create and save session with title and client")
  void shouldCreateAndSaveSessionWhenTitleAndClientProvided() {

    ChatSession result = useCase.createSession("My Chat", CLIENT_A, null, null);

    assertThat(result.getTitle()).isEqualTo("My Chat");
    assertThat(result.getOwnerIdValue()).isEqualTo(CLIENT_A);
    verify(repository).save(any(ChatSession.class));
  }

  @Test
  @DisplayName("should pin an owner-aware assembly when a session is created from skill revisions")
  void shouldPinAnOwnerAwareAssemblyWhenASessionIsCreatedFromSkillRevisions() {
    ArgumentCaptor<SessionAssembly> assembly = ArgumentCaptor.forClass(SessionAssembly.class);

    ChatSession result = useCase.createSession("Pinned", CLIENT_A, null, List.of("rev-1", "rev-2"));

    verify(sessionAssemblyRepository).save(assembly.capture());
    assertThat(assembly.getValue().getOwnerIdValue()).isEqualTo(CLIENT_A);
    assertThat(assembly.getValue().getSkillRevisionIds()).containsExactly("rev-1", "rev-2");
    assertThat(result.getAssemblyId()).isEqualTo(assembly.getValue().getId());
  }

  @Test
  @DisplayName("should resolve the skill revision ids pinned by the session assembly")
  void shouldResolveTheSkillRevisionIdsPinnedByTheSessionAssembly() {
    SessionAssembly assembly = SessionAssembly.assemble(OWNER_A, List.of("rev-1"), null);
    ChatSession session = ChatSession.createSession("Pinned", CLIENT_A, assembly.getId());
    when(repository.findByIdAndOwnerId(session.getId(), OWNER_A)).thenReturn(Optional.of(session));
    when(sessionAssemblyRepository.findByIdAndOwnerId(assembly.getId(), OWNER_A))
        .thenReturn(Optional.of(assembly));

    assertThat(useCase.findPinnedSkillRevisionIds(session.getId().toString(), CLIENT_A))
        .containsExactly("rev-1");
  }

  @Test
  @DisplayName("should resolve no pins when the session is missing, unpinned or malformed")
  void shouldResolveNoPinsWhenTheSessionIsMissingUnpinnedOrMalformed() {
    ChatSession unpinned = ChatSession.createSession("Plain", CLIENT_A, null);
    when(repository.findByIdAndOwnerId(unpinned.getId(), OWNER_A))
        .thenReturn(Optional.of(unpinned));

    assertThat(useCase.findPinnedSkillRevisionIds(unpinned.getId().toString(), CLIENT_A)).isEmpty();
    assertThat(useCase.findPinnedSkillRevisionIds(ChatSessionId.generateId().toString(), CLIENT_A))
        .isEmpty();
    assertThat(useCase.findPinnedSkillRevisionIds("not-a-uuid", CLIENT_A)).isEmpty();
    assertThat(useCase.findPinnedSkillRevisionIds(null, CLIENT_A)).isEmpty();
  }

  @Test
  @DisplayName("should create the default session with the default title when owner has none")
  void shouldCreateTheDefaultSessionWithTheDefaultTitleWhenOwnerHasNone() {
    when(repository.findAllByOwnerIdOrderByLastActivityAtDesc(OWNER_A)).thenReturn(List.of());
    ArgumentCaptor<ChatSession> saved = ArgumentCaptor.forClass(ChatSession.class);

    catchThrowable(() -> useCase.sendMessage("Hello", CLIENT_A));

    verify(repository, atLeastOnce()).save(saved.capture());
    assertThat(saved.getAllValues().getFirst().getTitle())
        .isEqualTo(SessionTitle.DEFAULT.getValue());
  }

  @Test
  @DisplayName("should return session when owned by client")
  void shouldReturnSessionWhenOwnedByClient() {
    ChatSession session =
        ChatSession.restoreSession(
            ChatSessionId.parseId("22222222-2222-2222-2222-222222222222"),
            "Test",
            Instant.now(),
            CLIENT_A);
    when(repository.findByIdAndOwnerId(
            ChatSessionId.parseId("22222222-2222-2222-2222-222222222222"), OWNER_A))
        .thenReturn(Optional.of(session));

    Optional<ChatSession> result =
        useCase.getSession("22222222-2222-2222-2222-222222222222", CLIENT_A);

    assertThat(result).isPresent().contains(session);
    verify(conversationMemoryRepository).loadMessages("22222222-2222-2222-2222-222222222222");
  }

  @Test
  @DisplayName("should return stored messages with their sources for an owned session")
  void shouldReturnStoredMessagesWithTheirSourcesForAnOwnedSession() {
    ChatSession session =
        ChatSession.restoreSession(
            ChatSessionId.parseId("22222222-2222-2222-2222-222222222222"),
            "Test",
            Instant.now(),
            CLIENT_A);
    when(repository.findByIdAndOwnerId(
            ChatSessionId.parseId("22222222-2222-2222-2222-222222222222"), OWNER_A))
        .thenReturn(Optional.of(session));
    ChatMessage reply = ChatMessage.createAssistantMessage("Hi!");
    when(conversationMemoryRepository.loadMessages("22222222-2222-2222-2222-222222222222"))
        .thenReturn(List.of(ChatMessage.createUserMessage("Hello"), reply));
    List<WebSource> cited = List.of(new WebSource("Spring", "https://spring.io", "Docs"));
    when(chatWebSourcesRepository.findByConversationId("22222222-2222-2222-2222-222222222222"))
        .thenReturn(Map.of(ContentHash.computeSha256("Hi!"), cited));

    SessionHistory history =
        useCase.findSessionHistoryWithSources("22222222-2222-2222-2222-222222222222", CLIENT_A);

    assertThat(history.messages()).hasSize(2);
    assertThat(history.findSources(reply)).isEqualTo(cited);
    assertThat(history.findSources(history.messages().getFirst())).isEmpty();
  }

  @Test
  @DisplayName("should throw when session not owned")
  void shouldThrowWhenSessionNotOwned() {
    when(repository.findByIdAndOwnerId(
            ChatSessionId.parseId("44444444-4444-4444-4444-444444444444"), OWNER_A))
        .thenReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                useCase.findSessionHistoryWithSources(
                    "44444444-4444-4444-4444-444444444444", CLIENT_A))
        .isInstanceOf(DomainException.class)
        .hasFieldOrPropertyWithValue("code", "SESSION_NOT_FOUND");
    verify(chatWebSourcesRepository, never()).findByConversationId(any());
  }

  @Test
  @DisplayName("should delete owned session")
  void shouldDeleteSessionWhenOwned() {
    ChatSession session =
        ChatSession.restoreSession(
            ChatSessionId.parseId("22222222-2222-2222-2222-222222222222"),
            "Test",
            Instant.now(),
            CLIENT_A);
    when(repository.findByIdAndOwnerId(
            ChatSessionId.parseId("22222222-2222-2222-2222-222222222222"), OWNER_A))
        .thenReturn(Optional.of(session));

    useCase.deleteSession("22222222-2222-2222-2222-222222222222", CLIENT_A);

    verify(conversationMemoryRepository).clearMessages("22222222-2222-2222-2222-222222222222");
    verify(chatWebSourcesRepository).deleteByConversationId("22222222-2222-2222-2222-222222222222");
    verify(repository).deleteById(ChatSessionId.parseId("22222222-2222-2222-2222-222222222222"));
    verify(eventPublisher)
        .publishEvent(new ChatSessionsErasedEvent(List.of("22222222-2222-2222-2222-222222222222")));
  }

  @Test
  @DisplayName("should erase all sessions for client")
  void shouldEraseAllSessionsWhenClientRequestsPrivacyDelete() {
    ChatSession owned =
        ChatSession.restoreSession(
            ChatSessionId.parseId("22222222-2222-2222-2222-222222222222"),
            "Test",
            Instant.now(),
            CLIENT_A);
    when(repository.findAllByOwnerIdOrderByLastActivityAtDesc(OWNER_A)).thenReturn(List.of(owned));

    useCase.deleteAllSessions(CLIENT_A);

    verify(conversationMemoryRepository).clearMessages("22222222-2222-2222-2222-222222222222");
    verify(chatWebSourcesRepository).deleteByConversationId("22222222-2222-2222-2222-222222222222");
    verify(repository).deleteById(ChatSessionId.parseId("22222222-2222-2222-2222-222222222222"));
    verify(eventPublisher)
        .publishEvent(new ChatSessionsErasedEvent(List.of("22222222-2222-2222-2222-222222222222")));
  }

  @Test
  @DisplayName("should return sessions for client")
  void shouldReturnSessionsWhenClientHasSessions() {
    List<ChatSession> sessions =
        List.of(
            ChatSession.createSession("Session 1", CLIENT_A, null),
            ChatSession.createSession("Session 2", CLIENT_A, null));
    when(repository.findAllByOwnerIdOrderByLastActivityAtDesc(OWNER_A)).thenReturn(sessions);

    List<ChatSession> result = useCase.listSessions(CLIENT_A);

    assertThat(result).hasSize(2);
  }
}
