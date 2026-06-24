package com.jobhunter.service;

import com.jobhunter.dto.JDAnalyzeRequest;
import com.jobhunter.vo.JDAnalysisVO;
import java.util.List;

/**
 * JD分析服务接口
 */
public interface JDAnalysisService {

    /**
     * 分析JD
     */
    JDAnalysisVO analyzeJD(Long userId, JDAnalyzeRequest request);

    /**
     * 获取用户的JD分析历史
     */
    List<JDAnalysisVO> getUserJDHistory(Long userId);

    /**
     * 获取单个JD分析详情
     */
    JDAnalysisVO getJDAnalysis(Long userId, Long jdId);

    /**
     * 删除JD分析记录
     */
    void deleteJDAnalysis(Long userId, Long jdId);
}
