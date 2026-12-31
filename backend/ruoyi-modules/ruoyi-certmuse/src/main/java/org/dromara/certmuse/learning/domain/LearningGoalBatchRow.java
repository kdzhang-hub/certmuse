// 学习目标的考试批次快照行。
package org.dromara.certmuse.learning.domain;

import java.time.LocalDate;

/** Server-resolved examination batch snapshot for a learning goal. */
public record LearningGoalBatchRow(String examBatchType, LocalDate targetExamDate) {
}
