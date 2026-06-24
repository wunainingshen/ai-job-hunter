package com.jobhunter.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobhunter.common.BusinessException;
import com.jobhunter.dto.AnswerSubmitRequest;
import com.jobhunter.entity.QuestionBank;
import com.jobhunter.entity.UserQuestionRecord;
import com.jobhunter.mapper.QuestionBankMapper;
import com.jobhunter.mapper.UserQuestionRecordMapper;
import com.jobhunter.service.QuestionBankService;
import com.jobhunter.vo.QuestionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class QuestionBankServiceImpl implements QuestionBankService {

    @Autowired
    private QuestionBankMapper questionMapper;

    @Autowired
    private UserQuestionRecordMapper recordMapper;

    @Override
    public Page<QuestionVO> getQuestions(Long userId, String category, Integer difficulty,
                                         Integer page, Integer size) {
        Page<QuestionBank> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<QuestionBank> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            wrapper.eq(QuestionBank::getCategory, category);
        }
        if (difficulty != null) {
            wrapper.eq(QuestionBank::getDifficulty, difficulty);
        }
        wrapper.orderByDesc(QuestionBank::getCreatedAt);

        Page<QuestionBank> questionPage = questionMapper.selectPage(pageParam, wrapper);

        // 获取用户做题记录
        Map<Long, UserQuestionRecord> recordMap = getUserRecords(userId);

        Page<QuestionVO> voPage = new Page<>(page, size, questionPage.getTotal());
        voPage.setRecords(questionPage.getRecords().stream()
                .map(q -> convertToVO(q, recordMap.get(q.getId())))
                .collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public QuestionVO getQuestionDetail(Long userId, Long questionId) {
        QuestionBank question = questionMapper.selectById(questionId);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }

        UserQuestionRecord record = recordMapper.selectOne(
                new LambdaQueryWrapper<UserQuestionRecord>()
                        .eq(UserQuestionRecord::getUserId, userId)
                        .eq(UserQuestionRecord::getQuestionId, questionId));

        return convertToVO(question, record);
    }

    @Override
    @Transactional
    public void submitAnswer(Long userId, AnswerSubmitRequest request) {
        QuestionBank question = questionMapper.selectById(request.getQuestionId());
        if (question == null) {
            throw new BusinessException("题目不存在");
        }

        UserQuestionRecord record = recordMapper.selectOne(
                new LambdaQueryWrapper<UserQuestionRecord>()
                        .eq(UserQuestionRecord::getUserId, userId)
                        .eq(UserQuestionRecord::getQuestionId, request.getQuestionId()));

        if (record == null) {
            record = new UserQuestionRecord();
            record.setUserId(userId);
            record.setQuestionId(request.getQuestionId());
            record.setIsCorrect(request.getIsCorrect());
            record.setAnswerText(request.getAnswerText());
            record.setIsCollected(false);
            record.setReviewCount(1);
            recordMapper.insert(record);
        } else {
            record.setIsCorrect(request.getIsCorrect());
            record.setAnswerText(request.getAnswerText());
            record.setReviewCount(record.getReviewCount() + 1);
            recordMapper.updateById(record);
        }

        log.info("用户{}提交答案: questionId={}, isCorrect={}", userId, request.getQuestionId(), request.getIsCorrect());
    }

    @Override
    @Transactional
    public void toggleCollect(Long userId, Long questionId) {
        UserQuestionRecord record = recordMapper.selectOne(
                new LambdaQueryWrapper<UserQuestionRecord>()
                        .eq(UserQuestionRecord::getUserId, userId)
                        .eq(UserQuestionRecord::getQuestionId, questionId));

        if (record == null) {
            record = new UserQuestionRecord();
            record.setUserId(userId);
            record.setQuestionId(questionId);
            record.setIsCollected(true);
            record.setReviewCount(0);
            recordMapper.insert(record);
        } else {
            record.setIsCollected(!record.getIsCollected());
            recordMapper.updateById(record);
        }
    }

    @Override
    public List<QuestionVO> getCollectedQuestions(Long userId) {
        List<UserQuestionRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<UserQuestionRecord>()
                        .eq(UserQuestionRecord::getUserId, userId)
                        .eq(UserQuestionRecord::getIsCollected, true));

        if (records.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> questionIds = records.stream()
                .map(UserQuestionRecord::getQuestionId)
                .collect(Collectors.toList());

        Map<Long, UserQuestionRecord> recordMap = records.stream()
                .collect(Collectors.toMap(UserQuestionRecord::getQuestionId, r -> r));

        return questionMapper.selectBatchIds(questionIds).stream()
                .map(q -> convertToVO(q, recordMap.get(q.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionVO> getWrongQuestions(Long userId) {
        List<UserQuestionRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<UserQuestionRecord>()
                        .eq(UserQuestionRecord::getUserId, userId)
                        .eq(UserQuestionRecord::getIsCorrect, false));

        if (records.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> questionIds = records.stream()
                .map(UserQuestionRecord::getQuestionId)
                .collect(Collectors.toList());

        Map<Long, UserQuestionRecord> recordMap = records.stream()
                .collect(Collectors.toMap(UserQuestionRecord::getQuestionId, r -> r));

        return questionMapper.selectBatchIds(questionIds).stream()
                .map(q -> convertToVO(q, recordMap.get(q.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getCategories() {
        List<QuestionBank> questions = questionMapper.selectList(null);

        Map<String, Map<String, Integer>> categoryMap = new LinkedHashMap<>();
        for (QuestionBank q : questions) {
            String cat = q.getCategory();
            String subCat = q.getSubCategory();

            categoryMap.computeIfAbsent(cat, k -> new LinkedHashMap<>());
            Map<String, Integer> subMap = categoryMap.get(cat);
            subMap.merge(subCat != null ? subCat : "其他", 1, Integer::sum);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        categoryMap.forEach((cat, subMap) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("category", cat);
            item.put("count", subMap.values().stream().mapToInt(Integer::intValue).sum());
            item.put("sub_categories", subMap);
            result.add(item);
        });

        return result;
    }

    @Override
    public List<QuestionVO> getRecommendedQuestions(Long userId, Integer limit) {
        // 获取用户做错的题目分类
        List<UserQuestionRecord> wrongRecords = recordMapper.selectList(
                new LambdaQueryWrapper<UserQuestionRecord>()
                        .eq(UserQuestionRecord::getUserId, userId)
                        .eq(UserQuestionRecord::getIsCorrect, false));

        Set<Long> answeredIds = new HashSet<>();
        Map<String, Integer> wrongCategoryCount = new HashMap<>();

        for (UserQuestionRecord record : wrongRecords) {
            answeredIds.add(record.getQuestionId());
            QuestionBank q = questionMapper.selectById(record.getQuestionId());
            if (q != null) {
                wrongCategoryCount.merge(q.getCategory(), 1, Integer::sum);
            }
        }

        // 按错误次数排序，优先推荐薄弱分类的题目
        String weakCategory = wrongCategoryCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        LambdaQueryWrapper<QuestionBank> wrapper = new LambdaQueryWrapper<>();
        if (weakCategory != null) {
            wrapper.eq(QuestionBank::getCategory, weakCategory);
        }
        if (!answeredIds.isEmpty()) {
            wrapper.notIn(QuestionBank::getId, answeredIds);
        }
        wrapper.last("LIMIT " + limit);

        List<QuestionBank> questions = questionMapper.selectList(wrapper);

        // 如果推荐不足，补充未答过的题目
        if (questions.size() < limit) {
            LambdaQueryWrapper<QuestionBank> extraWrapper = new LambdaQueryWrapper<>();
            if (!answeredIds.isEmpty()) {
                extraWrapper.notIn(QuestionBank::getId, answeredIds);
            }
            if (weakCategory != null) {
                extraWrapper.ne(QuestionBank::getCategory, weakCategory);
            }
            extraWrapper.last("LIMIT " + (limit - questions.size()));
            questions.addAll(questionMapper.selectList(extraWrapper));
        }

        return questions.stream()
                .map(q -> convertToVO(q, null))
                .collect(Collectors.toList());
    }

    private Map<Long, UserQuestionRecord> getUserRecords(Long userId) {
        List<UserQuestionRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<UserQuestionRecord>()
                        .eq(UserQuestionRecord::getUserId, userId));
        return records.stream()
                .collect(Collectors.toMap(UserQuestionRecord::getQuestionId, r -> r, (a, b) -> a));
    }

    private QuestionVO convertToVO(QuestionBank question, UserQuestionRecord record) {
        QuestionVO vo = new QuestionVO();
        vo.setId(question.getId());
        vo.setCategory(question.getCategory());
        vo.setSubCategory(question.getSubCategory());
        vo.setQuestion(question.getQuestion());
        vo.setAnswer(question.getAnswer());
        vo.setDifficulty(question.getDifficulty());

        if (question.getKeyPoints() != null) {
            vo.setKeyPoints(JSONArray.parseArray(question.getKeyPoints(), String.class));
        }
        if (question.getFollowUps() != null) {
            vo.setFollowUps(JSONArray.parseArray(question.getFollowUps(), String.class));
        }
        if (question.getTags() != null) {
            vo.setTags(JSONArray.parseArray(question.getTags(), String.class));
        }

        if (record != null) {
            vo.setIsCollected(record.getIsCollected());
            vo.setIsMastered(record.getIsCorrect());
        } else {
            vo.setIsCollected(false);
            vo.setIsMastered(null);
        }

        return vo;
    }
}
