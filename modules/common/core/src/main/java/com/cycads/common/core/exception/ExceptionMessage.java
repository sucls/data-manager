package com.cycads.common.core.exception;

import com.cycads.common.core.dataobj.Message;
import org.springframework.context.MessageSource;

import java.util.Locale;

public interface ExceptionMessage {
    Message getExceptionMessage();

    Message getExceptionMessage(MessageSource messageSource, Locale locale);
}
