package com.weiyun.food.service;


import com.weiyun.food.pojo.RespBean;

import java.io.IOException;

public interface LiveService {

    RespBean createLive(String liveName) throws IOException;

    RespBean deleteLive(String cid) throws IOException;

    RespBean getLives() throws IOException;

    RespBean getPull(String cid) throws IOException;
}

