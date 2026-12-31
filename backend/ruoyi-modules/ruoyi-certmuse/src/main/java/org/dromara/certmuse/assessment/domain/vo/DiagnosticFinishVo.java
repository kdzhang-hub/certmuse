// 交卷结果（状态、下一步、提交时间）。
package org.dromara.certmuse.assessment.domain.vo;

public record DiagnosticFinishVo(String sessionId, String diagnosticStatus, String nextAction, String submittedAt) { }
