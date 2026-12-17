package com.example.project4.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

/**
 * Address is an @Embeddable value object: it has no @Id and no table of its own.
 * Used with @Embedded (one address, columns go in students_info) or
 * @ElementCollection (many addresses, rows go in student_address).
 *
 * Address is stored in a Set, so equals and hashCode must be based on the fields.
 */
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class Address implements Serializable
{
    private static final long serialVersionUID = 1L;

    @JsonProperty("house_no")
    @JsonAlias({"HOUSE_NO", "HouseNo"})
    @Column(name = "house_no", length = 20)
    private String houseNo;

    @JsonProperty("street")
    @JsonAlias({"STREET", "Street"})
    @Column(name = "street", length = 200)
    private String street;

    @JsonProperty("city")
    @JsonAlias({"CITY", "City"})
    @Column(name = "city", length = 100)
    private String city;

    @JsonProperty("state")
    @JsonAlias({"STATE", "State"})
    @Column(name = "state", length = 100)
    private String state;

    @JsonProperty("pin_code")
    @JsonAlias({"PIN_CODE", "PinCode"})
    @Column(name = "pin_code", length = 10)
    private String pinCode;
}