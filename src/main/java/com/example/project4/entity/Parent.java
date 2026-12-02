package com.example.project4.entity;

import com.example.project4.audit.Auditable;
import com.example.project4.convertor.GenderConvertor;
import com.example.project4.enums.Gender;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import org.hibernate.envers.AuditTable;
import org.hibernate.envers.Audited;
import org.hibernate.envers.AuditOverride;
import org.hibernate.envers.NotAudited;

import java.io.Serializable;

@Audited(withModifiedFlag = true) // → Tracks Parent entity changes.
@AuditOverride(forClass = Auditable.class, isAudited = true) // → Includes inherited fields from Auditable class.
@AuditTable(value = "parents_info_history_audit", schema = "parents_audit_history_schema") // → Specifies the audit table name and schema for Parent entity.
@Entity(name = "ParentEntity")
@Table(name = "parents_info", schema = "parents_of_2025")
@NoArgsConstructor
@AllArgsConstructor
// @Builder: Your @Builder won't include the fields inherited from Auditable. If you want the builder to include createdBy, createdAt, updatedBy and updatedAt, use @SuperBuilder on both classes.
@SuperBuilder
@Getter
@Setter
@ToString
@EqualsAndHashCode(callSuper = true)
public class Parent extends Auditable implements Serializable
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