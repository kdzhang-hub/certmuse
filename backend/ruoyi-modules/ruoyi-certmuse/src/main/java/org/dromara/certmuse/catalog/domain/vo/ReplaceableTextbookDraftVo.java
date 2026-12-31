// 可被手动导入替换的教材草稿项。
package org.dromara.certmuse.catalog.domain.vo;

/** Draft textbook that can be replaced by a manual import. */
public record ReplaceableTextbookDraftVo(
    String id,
    String title,
    String edition,
    String syllabusVersionId
) {
}
