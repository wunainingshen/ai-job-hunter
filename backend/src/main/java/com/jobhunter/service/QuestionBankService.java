package com.jobhunter.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobhunter.dto.AnswerSubmitRequest;
import com.jobhunter.vo.QuestionVO;
import java.util.List;
import java.util.Map;

/**
 * 题库服务接口
 */
public interface QuestionBankService {

    /**
     * 分页查询题目
     */
    Page<QuestionVO> getQuestions(Long userId, String category, Integer difficulty,
                                  Integer page, Integer size);

    /**
     * 获取题目详情
     */
    QuestionVO getQuestionDetail(Long userId, Long questionId);

    /**
     * 提交答案
     */
    void submitAnswer(Long userId, AnswerSubmitRequest request);

    /**
     * 收藏/取消收藏题目
     */
    void toggleCollect(Long userId, Long questionId);

    /**
     * 获取收藏列表
     */
    List<QuestionVO> getCollectedQuestions(Long userId);

    /**
     * 获取错题列表
     */
    List<QuestionVO> getWrongQuestions(Long userId);

    /**
     * 获取分类列表
     */
    List<Map<String, Object>> getCategories();

    /**
     * 获取推荐题目
     */
    List<QuestionVO> getRecommendedQuestions(Long userId, Integer limit);
}
