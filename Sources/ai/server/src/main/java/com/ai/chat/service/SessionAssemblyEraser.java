package com.ai.chat.service;

import com.ai.account.domain.event.GuestLinkedToAccountEvent;
import com.ai.account.domain.event.OwnerErasureRequestedEvent;
import com.ai.chat.domain.repository.SessionAssemblyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Keeps session assemblies in step with owner erasure and guest-to-account merges. */
@Service
@RequiredArgsConstructor
public class SessionAssemblyEraser {

  private final SessionAssemblyRepository assemblyRepository;

  @EventListener
  @Transactional
  void handleOwnerErasureRequestedEvent(OwnerErasureRequestedEvent event) {
    assemblyRepository.deleteAllByOwnerId(event.ownerId());
  }

  @EventListener
  @Transactional
  void handleGuestLinkedToAccountEvent(GuestLinkedToAccountEvent event) {
    assemblyRepository.reassignOwnerId(event.fromOwnerId(), event.toOwnerId());
  }
}
