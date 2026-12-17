package com.example.project4.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;
import java.math.BigDecimal;

/** In Java, the terms @Embedded and @Embeddable are annotations from the Java Persistence API (JPA).
 *  @Embeddable is used whenever a group of fields belongs together as one concept but doesn't deserve its own table or identity. The common cases fall into a few patterns.
 *
 *  1) Value objects that repeat across entities
 *  This is the most common use. The same small concept appears in several entities, and you want one class for it instead of copying the fields.
 *  Typical examples:
 *  Address (home, office, shipping, billing)
 *  Money (amount + currency)
 *  DateRange (startDate + endDate)
 *  Coordinates (latitude + longitude)
 *  Contact (phone + email)
 *
 *  3. Composite primary keys
 *  When a table's identity is made of several columns, you use @EmbeddedId. The key class is an @Embeddable that implements equals and hashCode.
 *  @Embeddable public class EnrollmentId implements Serializable { private Long studentId; private Long courseId; // equals and hashCode are required }
 *  @Entity public class Enrollment { @EmbeddedId private EnrollmentId id; private LocalDate enrolledOn; }
 *  The enrollments table gets a primary key on (student_id, course_id).
 */
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@ToString // Fine as long as the entity has no lazy collections. Student only has an embedded Coordinates, so it's safe. If you later add a @OneToMany or @ElementCollection field, exclude it with @ToString.Exclude.
@EqualsAndHashCode
public class Coordinates implements Serializable
{
    private static final long serialVersionUID = 1L;

    @JsonProperty("latitude")
    @JsonAlias({"LATITUDE", "Latitude"})
    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitudeValue;

    @JsonProperty("longitude")
    @JsonAlias({"LONGITUDE", "Longitude"})
    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitudeValue;

    @JsonProperty("altitude")
    @JsonAlias({"ALTITUDE", "Altitude"})
    @Column(name = "altitude")
    private Double altitudeValue;

    @JsonProperty("accuracy_meters")
    @JsonAlias({"ACCURACY_METERS", "AccuracyMeters"})
    @Column(name = "accuracy_meters")
    private Double accuracyMetersValue;
}