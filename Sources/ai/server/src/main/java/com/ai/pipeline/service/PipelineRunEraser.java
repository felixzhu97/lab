package com.ai.pipeline.service;

import com.ai.account.domain.event.GuestLinkedToAccountEvent;
import com.ai.account.domain.event.OwnerErasureRequestedEvent;
import com.ai.pipeline.domain.repository.PipelineRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Keeps pipeline run facts in step with owner erasure and guest-to-account merges. */
@Service
@RequiredArgsConstructor
public class PipelineRunEraser {

  private final PipelineRunRepository runRepository;

  @EventListener
  @Transactional
  void handleOwnerErasureRequestedEvent(OwnerErasureRequestedEvent event) {
    runRepository.deleteAllByOwnerId(event.ownerId());
  }

  @EventListener
  @Transactional
  void handleGuestLinkedToAccountEvent(GuestLinkedToAccountEvent event) {
    runRepository.reassignOwnerId(event.fromOwnerId(), event.toOwnerId());
  }
}
