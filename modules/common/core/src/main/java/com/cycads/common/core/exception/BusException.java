package com.cycads.common.core.exception;

import com.cycads.common.core.constant.ResponseStatus;
import com.cycads.common.core.dataobj.Message;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.util.ObjectUtils;

import java.util.Locale;

public class BusException extends RuntimeException implements ExceptionMessage {

    private static final long serialVersionUID = 9169882688334906818L;
    @Getter
    @Setter
    private String code;

    @Getter
    @Setter
    private String[] args;
    private String i18nKey;

    public BusException(String msg) {
        this(ResponseStatus.FAIL.code(), msg);
    }

    private BusException(String i18nKey, String[] args) {
        this(ResponseStatus.FAIL.code(), i18nKey, args);
    }

    public BusException(String code, String i18nKey, String[] args) {
        this(code, i18nKey);
        this.args = args;
        this.i18nKey = i18nKey;
    }

    public BusException(String code, String msg) {
        super(msg);
        this.code = code;
    }

    public BusException(String msg, Throwable cause) {
        this(ResponseStatus.FAIL.code(), msg, cause);
    }

    public BusException(String code, String msg, Throwable cause) {
        super(msg, cause);
        this.code = code;
    }

    @Override
    public Message getExceptionMessage() {
        return Message.builder()
                .code(this.code)
                .info(this.getMessage())
                .build();
    }

    @Override
    public Message getExceptionMessage(MessageSource messageSource, Locale locale) {
        String msg = this.getMessage();
        if (!ObjectUtils.isEmpty(this.i18nKey)) {
            try {
                msg = messageSource.getMessage(this.i18nKey, this.args, locale);
            } catch (NoSuchMessageException ex) {
                msg = this.i18nKey;
            }
        }
        return Message.builder()
                .code(this.code)
                .info(msg)
                .build();
    }
}
