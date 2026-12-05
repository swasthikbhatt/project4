package com.example.project4.entity;

import com.example.project4.audit.Auditable;
import com.example.project4.convertor.GenderConvertor;
import com.example.project4.enums.Gender;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.envers.*;

import java.io.Serializable;

@Audited(withModifiedFlag = true) // → Tracks Parent entity changes. withModifiedFlag = true makes Envers add one extra boolean column per audited field in the history table. Each column records whether that field was changed in that revision.
@AuditOverrides({
        @AuditOverride(forClass = Occupation.class, isAudited = true),   // occupation fields in history
        @AuditOverride(forClass = Auditable.class, isAudited = true)     // created_by, created_at, updated_by, updated_at in history
}) // → Includes inherited fields from Occupation class. It tells Envers to also audit the fields that Parent inherits from Occupation.
@AuditTable(value = "parents_info_history_audit", schema = "parents_audit_history_schema") // → Specifies the audit table name and schema for Parent entity.
@Entity(name = "ParentEntity")
@Table(name = "parents_info", schema = "parents_of_2025")
@NoArgsConstructor
@AllArgsConstructor
// @Builder: Your @Builder won't include the fields inherited from Auditable. If you want the builder to include createdBy, createdAt, updatedBy and updatedAt, use @SuperBuilder on both classes.
@SuperBuilder(toBuilder = true)
@Getter
@Setter
@ToString(callSuper = true) // callSuper = true makes Lombok include the superclass's toString() output in the child's. Without it, Lombok prints only the fields declared in Parent itself.
@EqualsAndHashCode(callSuper = true)
public class Parent extends Occupation implements Serializable
{
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "parent_seq")
    @SequenceGenerator(name = "parent_seq", sequenceName = "parent_sequence", schema = "project4_sequences", initialValue = 1, allocationSize = 50)
    @Column(name = "parent_id")
    private Long id;

    @Column(name = "parent_name", nullable = false)
    private String parentName;

    @NotNull(message = "Gender cannot be null")
    @Convert(converter = GenderConvertor.class)
    @Column(name = "parent_gender", nullable = false, length = 1)
    private Gender gender;

    @Column(name = "parent_relationship", nullable = false)
    private String relationship;

    @NotAudited // sensitive: keep it out of parents_info_aud, Remains excluded from Envers history. It won't get a modified flag either, @NotAudited is the important part for sensitive data. Without it, the ID number would be copied into the history table on every change.
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Column(name = "parent_government_id_number", length = 20)
    private String governmentIdNumber;
}