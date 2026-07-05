package com.cycads.message.model;

import com.cycads.message.constant.MessageTargetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 消息接收对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticeMessageTarget implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 接收对象类型 */
    private MessageTargetType type;

    /** 接收对象标识：USER 为用户ID，ROLE 为角色ID，GROUP 为用户组ID，ROLE_GROUP 为角色组ID */
    private String value;
}
