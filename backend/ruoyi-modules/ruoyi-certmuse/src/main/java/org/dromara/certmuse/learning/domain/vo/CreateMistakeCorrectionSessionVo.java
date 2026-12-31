// 创建错题订正会话的返回。
package org.dromara.certmuse.learning.domain.vo;

/** Created frozen correction-session locator. */
public record CreateMistakeCorrectionSessionVo(String sessionId, int totalCount, String answerPath) {}
