package com.example.Dipl.repository.projection;

public interface AttemptAnswerDetailView {
    Integer getQuestionId();
    Integer getPosition();
    String getQuestionText();
    String getQuestionType();
    String getSelectedOptionText();
    String getFreeTextAnswer();
    Integer getScaleValue();
}