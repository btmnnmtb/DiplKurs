package com.example.Dipl.repository;

import com.example.Dipl.model.Test_attempts;
import com.example.Dipl.repository.projection.AssignedStudentProgressView;
import com.example.Dipl.repository.projection.AttemptAnswerView;
import com.example.Dipl.repository.projection.StudentAttemptHeaderView;
import com.example.Dipl.repository.projection.StudentCompletedTestView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TestAttemptsRepository extends JpaRepository<Test_attempts, Integer> {

    Optional<Test_attempts> findFirstByStudent_IdAndTest_IdAndFinishedAtIsNullOrderByStartedAtDesc(
            Integer studentId, Integer testId
    );
    @Query(value = """
    select
        u.id_users as studentId,
        concat(u.users_surname, ' ', u.users_name) as studentName,
        tas.assigned_at as assignedAt,
        ta.id_attempt as attemptId,
        ta.started_at as startedAt,
        ta.finished_at as finishedAt,
        ta.total_score as totalScore
    from test_assignments tas
    join users u on u.id_users = tas.student_user_id
    join tests t on t.id_test = tas.test_id
    left join lateral (
        select ta2.*
        from test_attempts ta2
        where ta2.test_id = tas.test_id
          and ta2.student_user_id = tas.student_user_id
        order by ta2.finished_at desc nulls last, ta2.started_at desc
        limit 1
    ) ta on true
    where tas.test_id = :testId
      and t.author_user_id = :authorId
    order by u.users_surname, u.users_name
    """, nativeQuery = true)
    List<AssignedStudentProgressView> findAssignedStudentsProgress(@Param("testId") Integer testId,
                                                                   @Param("authorId") Integer authorId);
    @Query(value = """
        select count(*) > 0
        from test_attempts ta
        join tests t on t.id_test = ta.test_id
        where ta.id_attempt = :attemptId
          and ta.test_id = :testId
          and t.author_user_id = :authorId
          and exists (
              select 1
              from test_assignments tas
              where tas.test_id = ta.test_id
                and tas.student_user_id = ta.student_user_id
          )
        """, nativeQuery = true)
    boolean canAuthorViewAttempt(@Param("testId") Integer testId,
                                 @Param("attemptId") Integer attemptId,
                                 @Param("authorId") Integer authorId);

    @Query(value = """
        select count(*) 
        from test_attempts ta
        where ta.test_id = :testId
          and ta.finished_at is not null
        """, nativeQuery = true)
    long countFinishedAttempts(@Param("testId") Integer testId);
    @Query(value = """
    select
        t.id_test as testId,
        ta.id_attempt as attemptId,
        t.title as testTitle,
        ta.finished_at as finishedAt,
        ta.total_score as totalScore
    from test_attempts ta
    join tests t on t.id_test = ta.test_id
    where ta.student_user_id = :studentId
      and ta.finished_at is not null
      and t.author_user_id = :psychologistId
    order by ta.finished_at desc
    """, nativeQuery = true)
    List<StudentCompletedTestView> findAccessibleCompletedAttemptsForStudent(@Param("studentId") Integer studentId,
                                                                             @Param("psychologistId") Integer psychologistId);

    @Query(value = """
    select count(*)
    from test_attempts ta
    join tests t on t.id_test = ta.test_id
    where ta.student_user_id = :studentId
      and ta.finished_at is not null
      and t.author_user_id = :psychologistId
    """, nativeQuery = true)
    long countAccessibleCompletedAttemptsForStudent(@Param("studentId") Integer studentId,
                                                    @Param("psychologistId") Integer psychologistId);

    @Query(value = """
    select
        t.id_test as testId,
        ta.id_attempt as attemptId,
        t.title as testTitle,
        concat_ws(' ', u.users_surname, u.users_name, u.users_midlename) as studentName,
        ta.started_at as startedAt,
        ta.finished_at as finishedAt,
        ta.total_score as totalScore
    from test_attempts ta
    join tests t on t.id_test = ta.test_id
    join users u on u.id_users = ta.student_user_id
    where ta.id_attempt = :attemptId
      and ta.student_user_id = :studentId
      and ta.finished_at is not null
      and t.author_user_id = :psychologistId
    """, nativeQuery = true)
    Optional<StudentAttemptHeaderView> findAccessibleAttemptHeader(@Param("studentId") Integer studentId,
                                                                   @Param("attemptId") Integer attemptId,
                                                                   @Param("psychologistId") Integer psychologistId);

    @Query(value = """
    select
        tq.positions as position,
        tq.question_text as questionText,
        coalesce(
            qo.option_text,
            aa.free_text_answer,
            case
                when aa.scale_value is not null then cast(aa.scale_value as text)
                else null
            end,
            '—'
        ) as answerText
    from attempt_answers aa
    join test_questions tq on tq.id_question = aa.question_id
    left join question_options qo on qo.id_option = aa.selected_option_id
    where aa.attempt_id = :attemptId
    order by tq.positions
    """, nativeQuery = true)
    List<AttemptAnswerView> findAttemptAnswersForView(@Param("attemptId") Integer attemptId);
}