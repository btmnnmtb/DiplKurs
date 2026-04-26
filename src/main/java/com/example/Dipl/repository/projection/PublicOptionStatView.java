package com.example.Dipl.repository.projection;

public interface PublicOptionStatView {
    Integer getQuestionId();
    String getQuestionText();
    Integer getOptionId();
    String getOptionText();
    Long getAnswersCount();
}