package com.example.Dipl.repository;

import com.example.Dipl.model.ScheduleSlots;
import com.example.Dipl.model.StatusRegistration;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ScheduleSlotsRepository extends JpaRepository<ScheduleSlots, Integer> {
    @Query("""
            select s from ScheduleSlots s
            where s.psychologist.id = :psyId
              and lower(s.status.name) = lower(:statusName)
              and s.startAt between :from and :to
            order by s.startAt asc
            """)
    List<ScheduleSlots> findFreeSlots(
            @Param("psyId") Integer psyId,
            @Param("statusName") String statusName,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ScheduleSlots s where s.id = :id")
    Optional<ScheduleSlots> findByIdForUpdate(@Param("id") Integer id);

    boolean existsByPsychologistIdAndStartAt(Integer psychologistId, OffsetDateTime startAt);

    @Query("""
               select s from ScheduleSlots s
               where s.psychologist.id = :psyId
                 and s.startAt > :after
                 and s.status = :status
               order by s.startAt asc
            """)
    List<ScheduleSlots> findFreeByPsychologist(@Param("psyId") Integer psyId,
                                               @Param("after") OffsetDateTime after,
                                               @Param("status") StatusRegistration status);

    @Query("""
                select s from ScheduleSlots s
                where s.psychologist.id = :psyId
                  and s.status.id = :statusId
                order by s.startAt asc
            """)
    List<ScheduleSlots> findFreeByPsychologist(@Param("psyId") Integer psyId,
                                               @Param("statusId") Integer statusId);

    @Query("""
        select s from ScheduleSlots s
        where s.psychologist.id = :psyId
          and lower(trim(s.status.name)) = lower(trim(:freeStatus))
          and s.startAt > :now
        order by s.startAt
    """)
    List<ScheduleSlots> findFreeFutureSlots(
            @Param("psyId") Integer psyId,
            @Param("freeStatus") String freeStatus,
            @Param("now") OffsetDateTime now
    );
    @Query("""
   select s from ScheduleSlots s
   where s.psychologist.id = :psyId
     and s.startAt > :after
     and s.status.id = :statusId
   order by s.startAt asc
""")
    List<ScheduleSlots> findFreeByPsychologistAfter(
            @Param("psyId") Integer psyId,
            @Param("after") OffsetDateTime after,
            @Param("statusId") Integer statusId
    );
}
