package com.cycads.base.dataaccess.web;

import com.cycads.base.dataaccess.annotation.DataAccess;
import com.cycads.base.dataaccess.annotation.DataAccessParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * 数据访问参数参数解析器
 */
@Slf4j
public class DataAccessParamArgumentResolver implements HandlerMethodArgumentResolver {

    private final DataAccessFinder dataAccessFinder;

    public DataAccessParamArgumentResolver(DataAccessFinder dataAccessFinder) {
        this.dataAccessFinder = dataAccessFinder;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasMethodAnnotation(DataAccess.class)
                && parameter.hasParameterAnnotation(DataAccessParam.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {

        DataAccess dataAccess = parameter.getMethodAnnotation(DataAccess.class);
        Set<String> data = new HashSet<>();
        if (dataAccess != null) {
            DataAccessParam dataAccessParam = parameter.getParameterAnnotation(DataAccessParam.class);
            if (dataAccessParam != null) {
                String authType = dataAccessParam.authType();
                // todo
            }
        }

        Class parameterType = parameter.getParameterType();
        if (Collection.class.isAssignableFrom(parameterType)) {
            return data;
        }

        return null;
    }
}
