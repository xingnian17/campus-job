package com.campusjob.vo;

import com.campusjob.entity.Evaluation;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class EvaluationVO extends Evaluation {

    private String fromName;
    private String toName;
    private String jobTitle;
}