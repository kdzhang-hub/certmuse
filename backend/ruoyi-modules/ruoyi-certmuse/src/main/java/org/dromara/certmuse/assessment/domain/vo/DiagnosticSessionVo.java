// 首次诊断会话（进度、导航、状态）。
package org.dromara.certmuse.assessment.domain.vo;

import java.util.List;

public record DiagnosticSessionVo(String sessionId, String status, String nextAction, long sessionVersion,
                                  int currentQuestionOrder, int answeredCount, int unansweredCount,
                                  List<NavigationVo> navigation, int estimatedDurationSeconds,
                                  long effectiveElapsedSeconds, String serverTime) {
    public record NavigationVo(int questionOrder, String state) { }
}
