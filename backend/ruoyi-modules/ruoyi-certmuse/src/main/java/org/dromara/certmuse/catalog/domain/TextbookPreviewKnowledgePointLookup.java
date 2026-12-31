// 教材导入预览用的知识点标题行。
package org.dromara.certmuse.catalog.domain;

/** Knowledge point title projection used to enrich textbook import previews. */
public record TextbookPreviewKnowledgePointLookup(
    long examSubjectId,
    String syllabusNumber,
    String syllabusTitle
) {
}
