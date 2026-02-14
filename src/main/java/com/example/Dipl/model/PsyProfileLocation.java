package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "psy_profile_locations")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class PsyProfileLocation {

    @EmbeddedId
    private PsyProfileLocationId id;

    // связь с психологом
    @MapsId("psyUserId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "psy_user_id", nullable = false)
    private Users psychologist;

    // связь с локацией
    @MapsId("locationId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Locations location;

}
