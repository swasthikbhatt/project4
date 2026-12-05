package com.example.project4.audit;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.Instant;

/* Why no @Entity on Auditable?
   @Entity means "this class has its own table and can be saved and queried by itself". You don't want that here. A table named auditable would be useless, since you never save a bare "auditable" record. You only want its fields to be reused.
   Why abstract?
   It tells readers (and the compiler) that nobody should ever write new Auditable(). It exists only to be extended.*/
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@Getter
@Setter
public abstract class Auditable implements Serializable
{
    private static final long serialVersionUID = 1L;

    @CreatedBy
    @Column(name = "created_by", nullable = false, updatable = false, length = 100)
    private String createdBy;

    /* timestamp(6) is the column type Hibernate generates for your Instant field. In your table it appears as created_at timestamp(6) with time zone NOT NULL.
       Precision	Example value	Resolution
       timestamp(0)	2026-12-03 10:15:30	seconds
       timestamp(3)	2026-12-03 10:15:30.123	milliseconds
       timestamp(6)	2026-12-03 10:15:30.123456	microseconds
       In PostgreSQL, 6 is the maximum. A plain timestamp with no number already defaults to 6, so Hibernate is just being explicit. Java's Instant can hold nanoseconds (9 digits), and anything beyond 6 digits is rounded off when saved.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedBy
    @Column(name = "updated_by", nullable = false, length = 100)
    private String updatedBy;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}