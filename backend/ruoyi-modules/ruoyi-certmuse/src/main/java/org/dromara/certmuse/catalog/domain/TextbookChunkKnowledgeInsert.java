// 内容块与知识点关联的写入行。
package org.dromara.certmuse.catalog.domain;

/** Row inserted into cm_chunk_knowledge during confirmation. */
public record TextbookChunkKnowledgeInsert(long id, long chunkId, long knowledgePointId) {
}
