// 首次诊断知识点叶子行。
package org.dromara.certmuse.assessment.domain;

import lombok.Data;

/** Diagnostic knowledge-leaf projection. */
@Data
public class DiagnosticLeafRow {
    private Long id; private Long examSubjectId; private Integer importance;
    private String syllabusNumber; private String syllabusTitle;
}
