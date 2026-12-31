// 引用计数统计投影。
package org.dromara.certmuse.catalog.domain;

/** Aggregated direct-reference count. */
public record ReferenceCountRow(long id, long referenceCount) {
}
