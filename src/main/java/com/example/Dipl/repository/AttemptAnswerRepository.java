package com.example.Dipl.repository;


import com.example.Dipl.model.Attempt_answers;
import com.example.Dipl.model.QuestionType;
import com.example.Dipl.repository.projection.AttemptAnswerDetailView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AttemptAnswerRepository extends JpaRepository<Attempt_answers, Integer> {

    Optional<Attempt_answers> findByAttempt_IdAndQuestion_Id(Integer attemptId, Integer questionId);

    boolean existsByAttempt_IdAndQuestion_Id(Integer attemptId, Integer questionId);

    long countByAttempt_Id(Integer attemptId);
    List<Attempt_answers> findByAttempt_Id(Integer attemptId);
    @Query(value = """
        select
            tq.id_question as questionId,
            tq.positions as position,
            tq.question_text as questionText,
            qt.name_question as questionType,
            qo.option_text as selectedOptionText,
            aa.free_text_answer as freeTextAnswer,
            aa.scale_value as scaleValue
        from attempt_answers aa
        join test_questions tq on tq.id_question = aa.question_id
        join question_type qt on qt.id_question_type = tq.question_type_id
        left join question_options qo on qo.id_option = aa.selected_option_id
        where aa.attempt_id = :attemptId
        order by tq.positions
        """, nativeQuery = true)
    List<AttemptAnswerDetailView> findAttemptDetails(@Param("attemptId") Integer attemptId);

}