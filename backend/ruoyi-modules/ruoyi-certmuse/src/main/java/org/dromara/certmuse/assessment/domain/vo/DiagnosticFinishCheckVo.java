// 交卷前检查结果（已答、未答、待保存数）。
package org.dromara.certmuse.assessment.domain.vo;

public record DiagnosticFinishCheckVo(int answeredCount, int unansweredCount, int pendingSaveCount,
                                      long sessionVersion, Integer firstUnansweredQuestionOrder) { }
