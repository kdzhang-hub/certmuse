// 阻止删除资格或版本的引用项。
package org.dromara.certmuse.catalog.domain.vo;

/** A resource type that blocks M01 deletion. */
public record QualificationVersionBlockerVo(String type, String label, long count) {
}
