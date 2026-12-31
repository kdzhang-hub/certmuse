// 进行中的 AI 生成句柄，可用于取消流式生成。
package org.dromara.certmuse.ai.client;

/** Cancels an in-flight provider generation. */
@FunctionalInterface
public interface AiGenerationHandle {
    void cancel();
}
