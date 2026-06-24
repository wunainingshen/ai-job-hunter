package com.jobhunter.service;

import java.util.List;
import java.util.Map;

/**
 * 模拟面试服务接口
 */
public interface InterviewService {

    /**
     * 开始模拟面试
     */
    Map<String, Object> startInterview(Long userId, Long jdId);

    /**
     * 发送面试回答并获取下一个问题
     */
    Map<String, Object> sendAnswer(Long userId, Long sessionId, String answer);
}
