package com.lab.kernel;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Layer supertype of mutable entities: update time and optimistic locking.
 */
@MappedSuperclass
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public abstract class AbstractEntity<IdT extends AbstractEmbeddable>
    extends AbstractImmutableEntity<IdT> {

  @UpdateTimestamp
  @ColumnDefault("now()")
  @Column(nullable = false)
  protected Instant updatedAt = createdAt;

  @Version
  @ColumnDefault("0")
  @Column(nullable = false)
  protected Long version;

  /** Creates a new entity with an assigned id. */
  protected AbstractEntity(IdT id) {
    super(id);
  }

  /**
   * Marks the entity changed, so its version increases even when only owned children changed.
   */
  protected void touch() {
    this.updatedAt = Instant.now();
  }
}
