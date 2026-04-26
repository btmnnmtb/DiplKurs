package com.example.Dipl.repository.projection;

import java.math.BigDecimal;

public interface PublicScaleStatView {
    Integer getQuestionId();
    String getQuestionText();
    BigDecimal getAvgValue();
    Integer getMinValue();
    Integer getMaxValue();
    Long getAnswersCount();
}