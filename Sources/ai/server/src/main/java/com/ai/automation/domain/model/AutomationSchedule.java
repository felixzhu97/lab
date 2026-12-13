package com.ai.automation.domain.model;

import com.ai.common.domain.model.AbstractToggleableNamedOwnerEntity;
import com.ai.common.domain.model.DomainStrings;
import com.ai.pipeline.domain.model.PipelineTemplateRevisionId;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

/** Automation schedule aggregate; it keeps its next run in step with its timing. */
@Entity
@DynamicUpdate
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class AutomationSchedule extends AbstractToggleableNamedOwnerEntity<ScheduleId> {

  /** next_run_at for a one-off schedule that has been claimed or has finished. */
  private static final Instant ONCE_TERMINAL_NEXT = Instant.parse("9999-12-31T23:59:59Z");

  private static final String SUBJECT_PREFIX = "[ExploreAI] ";
  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final int MAX_BRIEF = 4000;

  @NotNull @Valid @Embedded private ScheduleTiming timing;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 40, updatable = false)
  private AutomationActionType actionType;

  /** Pins a published pipeline template revision; draft edits must not drift schedule meaning. */
  @NotNull
  @Embedded
  @AttributeOverride(
      name = "value",
      column = @Column(name = "pipeline_template_revision_id", nullable = false))
  private PipelineTemplateRevisionId pipelineTemplateRevisionId;

  @NotBlank
  @Size(max = 320)
  @Column(nullable = false, length = 320)
  private String recipientEmail;

  @NotBlank
  @Column(nullable = false, columnDefinition = "clob")
  private String brief;

  @NotNull
  @Column(nullable = false)
  private Instant nextRunAt;

  @Column private Instant lastRunAt;

  private AutomationSchedule(
      String ownerId,
      String name,
      ScheduleTiming timing,
      String pipelineTemplateRevisionId,
      String recipientEmail,
      String brief,
      Instant nextRunAt) {
    super(ScheduleId.generateId(), ownerId, name);
    this.timing = Objects.requireNonNull(timing, "timing");
    this.actionType = AutomationActionType.RUN_PIPELINE_TEMPLATE;
    this.pipelineTemplateRevisionId = requireTemplateRevisionId(pipelineTemplateRevisionId);
    this.recipientEmail = requireEmail(recipientEmail);
    this.brief = requireBrief(brief);
    this.nextRunAt = Objects.requireNonNull(nextRunAt, "nextRunAt");
  }

  /** Creates an enabled cron schedule whose first run is the next fire time after {@code now}. */
  public static AutomationSchedule createSchedule(
      String ownerId,
      String name,
      String cronExpression,
      String timezone,
      String pipelineTemplateRevisionId,
      String recipientEmail,
      String brief,
      Instant now) {
    ScheduleTiming timing = ScheduleTiming.createCronTiming(cronExpression, timezone);
    return new AutomationSchedule(
        ownerId,
        name,
        timing,
        pipelineTemplateRevisionId,
        recipientEmail,
        brief,
        timing.calculateNextRunAt(now));
  }

  /** Creates an enabled one-off schedule that runs at {@code runAt}, which must be later. */
  public static AutomationSchedule createOneOffSchedule(
      String ownerId,
      String name,
      String timezone,
      String pipelineTemplateRevisionId,
      String recipientEmail,
      String brief,
      Instant runAt,
      Instant now) {
    return new AutomationSchedule(
        ownerId,
        name,
        ScheduleTiming.createOneOffTiming(timezone),
        pipelineTemplateRevisionId,
        recipientEmail,
        brief,
        requireFutureRunAt(runAt, now));
  }

  /**
   * Replaces the settings and re-arms the next run. A one-off schedule turns back on because it now
   * has a run to come.
   */
  public void update(
      String name,
      ScheduleTiming timing,
      Instant runAt,
      String pipelineTemplateRevisionId,
      String recipientEmail,
      String brief,
      Instant now) {
    rename(name);
    this.timing = Objects.requireNonNull(timing, "timing");
    this.pipelineTemplateRevisionId = requireTemplateRevisionId(pipelineTemplateRevisionId);
    this.recipientEmail = requireEmail(recipientEmail);
    this.brief = requireBrief(brief);
    if (timing.isOneOff()) {
      this.nextRunAt = requireFutureRunAt(runAt, now);
      this.enabled = true;
    } else {
      this.nextRunAt = timing.calculateNextRunAt(now);
    }
  }

  /**
   * Turns the schedule on and re-arms its next run.
   *
   * @throws IllegalArgumentException when a one-off schedule has no run left
   */
  public void enableSchedule(Instant now) {
    if (isOneOff()) {
      if (!hasPendingRun(now)) {
        throw new IllegalArgumentException(
            "One-shot schedule already completed; set a new runAt before enabling");
      }
    } else {
      this.nextRunAt = timing.calculateNextRunAt(now);
    }
    this.enabled = true;
  }

  /** Tells whether a run is still to come after {@code now}; a cron schedule always has one. */
  public boolean hasPendingRun(Instant now) {
    return !isOneOff() || getPendingRunAt().filter(runAt -> runAt.isAfter(now)).isPresent();
  }

  /** Returns when a one-off schedule will run, or empty once it has been claimed or finished. */
  public Optional<Instant> getPendingRunAt() {
    return isOneOff() && !ONCE_TERMINAL_NEXT.equals(nextRunAt)
        ? Optional.of(nextRunAt)
        : Optional.empty();
  }

  /** Returns the next_run_at written while a run is claimed, so other scanners skip it. */
  public Instant calculateClaimedNextRunAt(Instant now) {
    return isOneOff() ? ONCE_TERMINAL_NEXT : timing.calculateNextRunAt(now);
  }

  /**
   * Records a finished run; a one-off schedule turns off, a cron schedule moves to its next run.
   */
  public void completeRun(Instant finishedAt) {
    this.lastRunAt = Objects.requireNonNull(finishedAt, "finishedAt");
    if (isOneOff()) {
      this.nextRunAt = ONCE_TERMINAL_NEXT;
      this.enabled = false;
    } else {
      this.nextRunAt = timing.calculateNextRunAt(finishedAt);
    }
  }

  /** Builds the email that delivers a run's result to the recipient. */
  public EmailMessage composeResultEmail(String textBody, String htmlBody) {
    return new EmailMessage(recipientEmail, SUBJECT_PREFIX + getName(), textBody, htmlBody);
  }

  /** Tells whether the schedule runs only once. */
  public boolean isOneOff() {
    return timing.isOneOff();
  }

  private static Instant requireFutureRunAt(Instant runAt, Instant now) {
    if (runAt == null) {
      throw new IllegalArgumentException("runAt is required for ONCE schedules");
    }
    if (!runAt.isAfter(now)) {
      throw new IllegalArgumentException("One-shot runAt must be in the future");
    }
    return runAt;
  }

  private static PipelineTemplateRevisionId requireTemplateRevisionId(
      String pipelineTemplateRevisionId) {
    return PipelineTemplateRevisionId.parseId(
        DomainStrings.requireNonBlank(pipelineTemplateRevisionId, "pipelineTemplateRevisionId"));
  }

  private static String requireEmail(String email) {
    if (email == null || email.isBlank()) {
      throw new IllegalArgumentException("Recipient email cannot be null or blank");
    }
    String trimmed = email.trim().toLowerCase(Locale.ROOT);
    if (trimmed.length() > 320 || !EMAIL_PATTERN.matcher(trimmed).matches()) {
      throw new IllegalArgumentException("Recipient email is invalid");
    }
    return trimmed;
  }

  private static String requireBrief(String brief) {
    return DomainStrings.truncate(DomainStrings.requireNonBlank(brief, "brief"), MAX_BRIEF);
  }
}
