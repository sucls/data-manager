package com.cycads.sso.server.util;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.web.util.WebUtils;

/**
 * WebRequestUtils
 */
public class WebRequestUtils {

    /**
     *
     * @param servletRequest
     * @return
     */
    public static String getClientId(HttpServletRequest servletRequest) {
        // servletRequest.getSession().getAttribute("SPRING_SECURITY_CONTEXT")
        var request = servletRequest.getSession().getAttribute("SPRING_SECURITY_SAVED_REQUEST");
        if (request != null && request instanceof SavedRequest savedRequest) {
            return WebUtils.findParameterValue(savedRequest.getParameterMap(), "client_id");
        }
        return null;
    }

}
