package com.example.Dipl.repository;

import com.example.Dipl.Config.TestStatus;
import com.example.Dipl.model.Test;
import com.example.Dipl.model.Test_attempts;
import com.example.Dipl.model.Visibility;
import com.example.Dipl.repository.projection.PublicOptionStatView;
import com.example.Dipl.repository.projection.PublicScaleStatView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TestRepository extends JpaRepository<Test, Integer> {
    @Query("""
              select distinct t
              from Test t
              left join TestAssignment a on a.test.id = t.id and a.student.id = :studentId
              where t.visibility.nameVisibility = 'PUBLIC' or a.id is not null
              order by t.createdAt desc
            """)
    List<Test> findAvailableForStudent(Integer studentId);


    Optional<Test> findTestByAuthor(String author);

    List<Test> findByAuthorIdOrderByCreatedAtDesc(Integer authorId);

    List<Test> findAllByVisibility_NameVisibilityOrderByCreatedAtDesc(String nameVisibility);

    @Query("""
            select t from Test t
            where t.visibility.nameVisibility = 'ASSIGNED'
            and exists (
              select 1 from TestAssignment a
              where a.test.id = t.id and a.student.id = :studentId
            )
            order by t.createdAt desc
            """)
    List<Test> findAssignedForStudent(@Param("studentId") Integer studentId);
        @Query("""
                    select t
                    from Test t
                    join fetch t.visibility v
                    join fetch t.author a
                    where t.id = :testId
                """)
        Optional<Test> findFullById(@Param("testId") Integer testId);

        @Query("""
                    select count(t) > 0
                    from Test t
                    where t.id = :testId
                      and t.visibility.nameVisibility = 'PUBLIC'
                """)
        boolean isPublicTest(@Param("testId") Integer testId);

        @Query("""
                    select count(t) > 0
                    from Test t
                    where t.id = :testId
                      and t.visibility.nameVisibility = 'ASSIGNED'
                      and t.author.id = :authorId
                """)
        boolean isAssignedTestOfAuthor(@Param("testId") Integer testId,
                                       @Param("authorId") Integer authorId);

        @Query(value = """
                select
                    tq.id_question as questionId,
                    tq.question_text as questionText,
                    qo.id_option as optionId,
                    qo.option_text as optionText,
                    count(aa.id_answer) as answersCount
                from tests t
                join visibility v on v.id_visibility = t.visibility_id
                join test_questions tq on tq.test_id = t.id_test
                join question_options qo on qo.question_id = tq.id_question
                left join attempt_answers aa
                       on aa.question_id = tq.id_question
                      and aa.selected_option_id = qo.id_option
                left join test_attempts ta
                       on ta.id_attempt = aa.attempt_id
                      and ta.finished_at is not null
                where t.id_test = :testId
                  and v.name_visibility = 'PUBLIC'
                group by tq.id_question, tq.question_text, tq.positions,
                         qo.id_option, qo.option_text, qo.positions
                order by tq.positions, qo.positions
                """, nativeQuery = true)
        List<PublicOptionStatView> findPublicOptionStats(@Param("testId") Integer testId);

        @Query(value = """
                select
                    tq.id_question as questionId,
                    tq.question_text as questionText,
                    round(avg(aa.scale_value)::numeric, 2) as avgValue,
                    min(aa.scale_value) as minValue,
                    max(aa.scale_value) as maxValue,
                    count(aa.id_answer) as answersCount
                from tests t
                join visibility v on v.id_visibility = t.visibility_id
                join test_questions tq on tq.test_id = t.id_test
                join question_type qt on qt.id_question_type = tq.question_type_id
                join attempt_answers aa on aa.question_id = tq.id_question
                join test_attempts ta
                     on ta.id_attempt = aa.attempt_id
                    and ta.finished_at is not null
                where t.id_test = :testId
                  and v.name_visibility = 'PUBLIC'
                  and qt.name_question = 'Числовой ответ'
                group by tq.id_question, tq.question_text, tq.positions
                order by tq.positions
                """, nativeQuery = true)
        List<PublicScaleStatView> findPublicScaleStats(@Param("testId") Integer testId);

    List<Test> findByVisibility_NameVisibilityOrderByCreatedAtDesc(String visibilityName);

    List<Test> findByVisibility_NameVisibilityAndAuthor_IdNotOrderByCreatedAtDesc(String visibilityName, Integer authorId);
    }




