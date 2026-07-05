package com.cycads.message.controller;

import com.cycads.common.base.controller.BaseController;
import com.cycads.message.entity.Message;
import com.cycads.message.model.NoticeMessage;
import com.cycads.message.service.MessageQueryService;
import com.cycads.message.service.MessageSendingService;
import com.cycads.message.service.MessageService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 消息 REST 接口
 */
@RestController
@RequestMapping("/message")
public class MessageController extends BaseController<Message, Long> {

    private final MessageService messageService;
    private final MessageQueryService messageQueryService;
    private final MessageSendingService messageSendingService;

    public MessageController(MessageService messageService,
                             MessageQueryService messageQueryService,
                             MessageSendingService messageSendingService) {
        super(messageService);
        this.messageService = messageService;
        this.messageQueryService = messageQueryService;
        this.messageSendingService = messageSendingService;
    }

    @PostMapping("/send")
    public void send(@RequestBody NoticeMessage noticeMessage) {
        messageSendingService.send(noticeMessage);
    }

    @GetMapping("/unread")
    public List<NoticeMessage> unread(Authentication authentication,
                                      @RequestParam(required = false) String roles) {
        String userId = authentication == null ? null : authentication.getName();
        return messageQueryService.listUnread(userId, parseRoles(roles));
    }

    @GetMapping("/unread-count")
    public long unreadCount(Authentication authentication,
                            @RequestParam(required = false) String roles) {
        String userId = authentication == null ? null : authentication.getName();
        return messageQueryService.countUnread(userId, parseRoles(roles));
    }

    @PostMapping("/{id}/read")
    public void markRead(Authentication authentication, @PathVariable Long id) {
        String userId = authentication == null ? null : authentication.getName();
        messageQueryService.markRead(id, userId);
    }

    @PostMapping("/read-all")
    public void markAllRead(Authentication authentication) {
        String userId = authentication == null ? null : authentication.getName();
        messageQueryService.markAllRead(userId);
    }

    private List<String> parseRoles(String roles) {
        if (roles == null || roles.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.asList(roles.split(","));
    }
}
