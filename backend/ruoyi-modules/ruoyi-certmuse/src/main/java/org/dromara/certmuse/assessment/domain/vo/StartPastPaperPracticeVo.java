// 开始/继续真题练习的回执。
package org.dromara.certmuse.assessment.domain.vo;

/** Receipt for starting or resuming a past-paper practice session. */
public record StartPastPaperPracticeVo(String sessionId, int totalCount, String answerPath) {}
