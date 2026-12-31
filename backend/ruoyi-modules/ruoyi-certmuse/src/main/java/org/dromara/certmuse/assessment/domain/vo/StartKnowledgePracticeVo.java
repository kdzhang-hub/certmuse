// 创建知识点练习会话的返回。
package org.dromara.certmuse.assessment.domain.vo;

/** Result of atomically creating a self-practice session. */
public record StartKnowledgePracticeVo(String sessionId, int totalCount, String answerPath) {
}
