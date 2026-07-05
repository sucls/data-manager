package com.cycads.message.constant;

/**
 * 消息发送通道
 * <p>
 * 未来可通过新增通道枚举并扩展对应的 {@code MessageSender} 实现来支持短信、邮件、推送等。
 */
public enum MessageChannel {
    SYSTEM,
    SMS,
    EMAIL,
    PUSH
}
