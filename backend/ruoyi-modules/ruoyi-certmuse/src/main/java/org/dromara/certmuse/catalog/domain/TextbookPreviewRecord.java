// 教材导入预览原始行。
package org.dromara.certmuse.catalog.domain;

/** Raw preview row loaded from textbook import staging data. */
public record TextbookPreviewRecord(
    int lineNo,
    String sourceKey,
    String rawRecord,
    int issueCount
) {
}
