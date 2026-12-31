// 保存诊断草稿的返回（已答数、版本等）。
package org.dromara.certmuse.assessment.domain.vo;

public record DiagnosticDraftVo(String savedAt, boolean answered, int answeredCount, long sessionVersion) { }
