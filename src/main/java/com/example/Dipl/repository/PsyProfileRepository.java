package com.example.Dipl.repository;

import com.example.Dipl.DTOModel.PsychologistCardDto;
import com.example.Dipl.model.PsyProfile;
import com.example.Dipl.model.PsyProfileLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PsyProfileRepository extends JpaRepository<PsyProfile, Integer> {
    Optional<PsyProfile> findByUserId(Integer userId);

    @Query("""
                select new com.example.Dipl.DTOModel.PsychologistCardDto(
                    u.id,
                    concat(coalesce(u.surname, ''), ' ', coalesce(u.name, ''), ' ', coalesce(u.midlename, '')),
                    u.age,
                    case when af is null then null else concat('/api/files/', af.id) end,
                    pp.workExperience,
                    e.name
                )
                from PsyProfile pp
                join pp.user u
                join pp.education e
                left join u.avatarFile af
                where u.role_id.roleName = 'Психолог'
                order by u.surname asc, u.name asc
            """)
    List<PsychologistCardDto> findCatalogCards();
    @Query("""
    select trim(concat(
        coalesce(u.surname, ''), ' ',
        coalesce(u.name, ''), ' ',
        coalesce(u.midlename, '')
    ))
    from PsyProfile pp
    join pp.user u
    where u.id = :userId
""")
    String findFullNameByUserId(Integer userId);


}