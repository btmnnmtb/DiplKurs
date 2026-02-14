package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class PsyProfileLocationId implements Serializable {

    @Column(name = "psy_user_id")
    private Integer psyUserId;

    @Column(name = "location_id")
    private Integer locationId;
}
