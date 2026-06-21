package com.pb.irc.osbbcore.config.security;

import com.pb.irc.osbbcore.dto.UserSessionDto;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class UserSessionArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        // Говорим Spring: "Если в параметрах метода контроллера написан тип UserSessionDto — этот класс знает, что делать!"
        return parameter.getParameterType().equals(UserSessionDto.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        // Достаем нашу сессию из атрибутов запроса, используя константу
        return webRequest.getAttribute(
                SecurityConstants.CURRENT_USER_SESSION_ATTR,
                RequestAttributes.SCOPE_REQUEST
        );
    }
}
