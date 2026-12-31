// 大模型客户端接口：可取消的流式对话补全。
package org.dromara.certmuse.ai.client;

import org.dromara.certmuse.ai.domain.AiModelRequest;

/** Provider adapter for a cancellable streaming chat completion. */
public interface AiModelClient {
    AiGenerationHandle stream(AiModelRequest request, AiModelStreamListener listener);
}
