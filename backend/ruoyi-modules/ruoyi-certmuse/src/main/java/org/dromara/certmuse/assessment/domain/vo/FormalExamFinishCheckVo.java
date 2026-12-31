// 正式考试交卷前检查摘要。
package org.dromara.certmuse.assessment.domain.vo;

/** Server-authoritative summary shown before formal submission. */
public record FormalExamFinishCheckVo(long sessionVersion, int answeredCount, int unansweredCount,
                                      int totalCount, boolean canFinish) { }
