// 创建 AI 答疑会话的返回结果。
package org.dromara.certmuse.assessment.domain.vo;

/** Idempotent conversation creation result. */
public record CreatePracticeAiConversationVo(boolean created, PracticeAiConversationVo conversation) {
}
