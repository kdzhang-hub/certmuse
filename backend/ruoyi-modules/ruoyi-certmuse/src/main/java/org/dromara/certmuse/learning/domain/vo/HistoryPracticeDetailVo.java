// 练习历史详情。
package org.dromara.certmuse.learning.domain.vo;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** Full frozen replay of one completed practice session. */
public record HistoryPracticeDetailVo(
    String sessionId, String practiceType, String title, LookupVo subject,
    OffsetDateTime startedAt, OffsetDateTime completedAt, SummaryVo summary,
    List<QuestionVo> questions
) {
    public record LookupVo(String id, String name) { }
    public record SummaryVo(int questionCount, int answeredCount, int correctCount,
                            int incorrectCount, int unansweredCount) { }
    public record QuestionVo(String questionId, int questionOrder, String questionType, String difficulty,
                             String stem, String selectionMode, List<OptionVo> options, List<ImageVo> images,
                             List<LookupVo> knowledgePoints, SubmissionVo submission, ResultVo result) { }
    public record OptionVo(String label, String content) { }
    public record ImageVo(int sortOrder, String url, String altText) { }
    public record SubmissionVo(List<String> selectedOptionLabels, String textAnswer, boolean unanswered,
                               OffsetDateTime submittedAt) { }
    public record ResultVo(Boolean correct, String score, String maxScore, BigDecimal scoreRate,
                           List<String> correctOptionLabels, String referenceAnswer, String analysis,
                           String gradingStatus, String gradingSource, Integer gradingRevisionNo,
                           String aiFeedback, List<GradingItemVo> gradingItems) { }
    public record GradingItemVo(String code, String description, BigDecimal weight, BigDecimal scoreRate) { }
}
