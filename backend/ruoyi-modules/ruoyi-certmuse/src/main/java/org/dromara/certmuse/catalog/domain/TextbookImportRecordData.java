// 教材导入单条记录数据（已校验）。
package org.dromara.certmuse.catalog.domain;

/** Validated textbook staging record. */
public record TextbookImportRecordData(long id, String rawRecord) {
}
