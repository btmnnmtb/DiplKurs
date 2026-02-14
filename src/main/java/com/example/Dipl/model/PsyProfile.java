package com.example.Dipl.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import javax.xml.stream.Location;
import java.math.BigDecimal;

@Entity
@Table(name = "psy_profile")
@Getter @Setter
public class PsyProfile {

    @Id
    @Column(name = "user_id")
    private Integer userId;


    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "education_id", nullable = false)
    private Education education;

    // фото психолога (не аватар, а фото профиля)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "photo_file_id")
    private UserFile photoFile;

    // numeric(4,1)
    @Column(name = "work_experience", precision = 4, scale = 1)
    private BigDecimal workExperience;
    @ManyToMany
    @JoinTable(
            name = "psy_profile_locations",
            joinColumns = @JoinColumn(name = "psy_user_id", referencedColumnName = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "location_id", referencedColumnName = "id_locations")
    )
    private java.util.Set<Locations> locations = new java.util.HashSet<>();
}
