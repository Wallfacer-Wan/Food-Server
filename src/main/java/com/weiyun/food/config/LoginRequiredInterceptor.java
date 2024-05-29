package com.weiyun.food.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/24 - 18:09
 * @Version:v1.0
 */
@Component
public class LoginRequiredInterceptor implements HandlerInterceptor {
    @Autowired
    private HostHolder hostHolder;

    @Override
    //在请求最初拦截
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //尝试获取当前用户，取得到就是登陆了，没取到就是没登陆

        //判断一下拦截的是不是方法
        if (handler instanceof HandlerMethod) {//只拦截方法不拦截静态资源
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            //获取Method对象
            Method method = handlerMethod.getMethod();
            //尝试取LoginRequired注解
            LoginRequired loginRequired = method.getAnnotation(LoginRequired.class);
            if (loginRequired != null && hostHolder.getUser() == null) {
                response.sendRedirect(request.getContextPath() + "/user/login");
                System.out.println("未登录");
                return false;
            }
        }
        return true;
    }
}

