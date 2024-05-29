package com.weiyun.food.utils;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/24 - 17:53
 * @Version:v1.0
 */
public class CookieUtil {
    //从请求中获取对应cookie
    public static String getValue(HttpServletRequest request, String name){
        if(request==null || name==null){
            throw new IllegalArgumentException("参数不能为空");
        }

        Cookie[] cookies = request.getCookies();
        if(cookies!=null){
            for(Cookie cookie:cookies){
                if(cookie.getName().equals(name)){
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}

