// 最近一次知识导入信息。
package org.dromara.certmuse.catalog.domain.vo;

import java.time.OffsetDateTime;

public record LatestKnowledgeImportVo(
    String batchId,
    OffsetDateTime finishedTime,
    String sourceFileName,
    Integer generatedCount
) {
}
