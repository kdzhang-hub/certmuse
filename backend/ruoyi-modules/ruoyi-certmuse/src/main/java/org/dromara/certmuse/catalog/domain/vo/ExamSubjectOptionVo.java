// 导入时可选的考试科目。
package org.dromara.certmuse.catalog.domain.vo;

/**
 * Exam subject option available to an import request.
 */
public record ExamSubjectOptionVo(String id, Integer subjectNo, String label) {
}
