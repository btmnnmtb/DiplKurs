package com.example.Dipl.repository;

import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StatsRepository {
    @Query(value = """
    select
      o.id_option as optionId,
      o.option_text as optionText,
      count(a.id_answer) as cnt,
      (count(a.id_answer) * 100.0) / nullif(t.total_cnt, 0) as percent
    from question_options o
    left join attempt_answers a on a.selected_option_id = o.id_option
    join (
      select aa.question_id, count(*) as total_cnt
      from attempt_answers aa
      join test_attempts ta on ta.id_attempt = aa.attempt_id
      where aa.question_id = :questionId and ta.finished_at is not null
      group by aa.question_id
    ) t on t.question_id = o.question_id
    where o.question_id = :questionId
    group by o.id_option, o.option_text, t.total_cnt
    order by o.id_option
  """, nativeQuery = true)
    List<OptionStatView> optionStats(Long questionId);
}