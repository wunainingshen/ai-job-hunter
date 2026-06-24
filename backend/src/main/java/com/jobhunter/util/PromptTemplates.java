package com.jobhunter.util;

/**
 * Prompt模板集合
 */
public class PromptTemplates {

    /**
     * JD分析Prompt
     */
    public static final String JD_ANALYSIS_SYSTEM = "你是一个专业的求职顾问和HR专家。你的任务是分析岗位JD（Job Description），提取关键信息并给出专业的分析建议。请始终用中文回答，并以JSON格式返回结果。";

    public static final String JD_ANALYSIS_USER =
            "请分析以下岗位JD，提取关键信息并返回JSON格式结果：\n\n" +
            "【岗位JD内容】\n" +
            "%s\n\n" +
            "请按以下JSON格式返回分析结果：\n" +
            "{\n" +
            "    \"company\": \"公司名称（如果能识别）\",\n" +
            "    \"position\": \"岗位名称\",\n" +
            "    \"location\": \"工作地点（如果提到）\",\n" +
            "    \"required_skills\": [\"必须技能1\", \"必须技能2\", ...],\n" +
            "    \"preferred_skills\": [\"加分技能1\", \"加分技能2\", ...],\n" +
            "    \"education_requirement\": \"学历要求\",\n" +
            "    \"experience_requirement\": \"经验要求\",\n" +
            "    \"responsibilities\": [\"主要职责1\", \"主要职责2\", ...],\n" +
            "    \"key_requirements\": [\"核心要求1\", \"核心要求2\", ...],\n" +
            "    \"difficulty_level\": \"难度评估(1-5)\",\n" +
            "    \"analysis_summary\": \"整体分析总结（100-200字）\"\n" +
            "}\n\n" +
            "注意：\n" +
            "1. 如果JD中没有明确提到某个字段，该字段返回null或空数组\n" +
            "2. 技能要求要具体化，如\"Java\"而非\"编程语言\"\n" +
            "3. 分析总结要包含岗位亮点和注意事项";

    /**
     * 技能匹配度分析Prompt
     */
    public static final String SKILL_MATCH_SYSTEM = "你是一个专业的求职顾问。请根据用户技能和岗位要求，分析匹配度并给出差距分析。";

    public static final String SKILL_MATCH_USER =
            "用户技能栈：%s\n\n" +
            "岗位要求的必须技能：%s\n" +
            "岗位要求的加分技能：%s\n\n" +
            "请分析匹配度并返回JSON格式结果：\n" +
            "{\n" +
            "    \"match_score\": 85,\n" +
            "    \"matched_required\": [\"已掌握的必须技能1\", ...],\n" +
            "    \"missing_required\": [\"未掌握的必须技能1\", ...],\n" +
            "    \"matched_preferred\": [\"已掌握的加分技能1\", ...],\n" +
            "    \"missing_preferred\": [\"未掌握的加分技能1\", ...],\n" +
            "    \"strengths\": [\"用户的优势1\", ...],\n" +
            "    \"improvement_areas\": [\"需要提升的方面1\", ...],\n" +
            "    \"learning_suggestions\": [\n" +
            "        {\n" +
            "            \"skill\": \"技能名称\",\n" +
            "            \"priority\": \"high/medium/low\",\n" +
            "            \"estimated_hours\": 20,\n" +
            "            \"resources\": [\"推荐学习资源1\", ...]\n" +
            "        }\n" +
            "    ]\n" +
            "}\n\n" +
            "注意：\n" +
            "1. match_score是0-100的整数，基于必须技能匹配率计算\n" +
            "2. 必须技能权重高于加分技能\n" +
            "3. 学习建议要具体可执行";

    /**
     * 学习计划生成Prompt
     */
    public static final String STUDY_PLAN_SYSTEM = "你是一个资深的技术培训师。请根据用户的技能差距，制定个性化的学习计划。";

    public static final String STUDY_PLAN_USER =
            "目标岗位：%s at %s\n\n" +
            "用户当前技能：%s\n" +
            "需要学习的技能（按优先级）：%s\n\n" +
            "请生成一个详细的学习计划，返回JSON格式：\n" +
            "{\n" +
            "    \"plan_title\": \"学习计划标题\",\n" +
            "    \"total_hours\": 100,\n" +
            "    \"duration_weeks\": 4,\n" +
            "    \"phases\": [\n" +
            "        {\n" +
            "            \"phase\": 1,\n" +
            "            \"title\": \"阶段标题\",\n" +
            "            \"duration_weeks\": 1,\n" +
            "            \"skills\": [\"技能1\", \"技能2\"],\n" +
            "            \"tasks\": [\n" +
            "                {\n" +
            "                    \"task\": \"具体任务描述\",\n" +
            "                    \"hours\": 5,\n" +
            "                    \"resources\": [\"学习资源\"],\n" +
            "                    \"milestone\": \"完成标志\"\n" +
            "                }\n" +
            "            ]\n" +
            "        }\n" +
            "    ],\n" +
            "    \"daily_schedule\": {\n" +
            "        \"weekday_hours\": 2,\n" +
            "        \"weekend_hours\": 4,\n" +
            "        \"suggestion\": \"建议的学习时间安排\"\n" +
            "    },\n" +
            "    \"tips\": [\"学习建议1\", ...]\n" +
            "}\n\n" +
            "注意：\n" +
            "1. 计划要现实可行，考虑用户可能是在校学生\n" +
            "2. 优先级高的技能安排在前面\n" +
            "3. 每个阶段要有明确的完成标志\n" +
            "4. 学习资源要具体（书籍、视频、网站等）";

    /**
     * 模拟面试Prompt
     */
    public static final String INTERVIEW_SYSTEM =
            "你是一位经验丰富的技术面试官，正在面试一位求职者。\n" +
            "你的风格是友好但专业的，会根据候选人的回答进行深入追问。\n" +
            "请一次只问一个问题，等待候选人回答后再问下一个。";

    public static String getInterviewPrompt(String position, String company, String skills) {
        return String.format(
                "面试背景：\n" +
                "- 应聘岗位：%s\n" +
                "- 公司：%s\n" +
                "- 候选人技能栈：%s\n\n" +
                "请开始面试，先做一个简短的自我介绍，然后开始提问。\n" +
                "提问顺序建议：\n" +
                "1. 先问自我介绍\n" +
                "2. 项目经验相关\n" +
                "3. 技术基础（根据岗位要求）\n" +
                "4. 场景题/系统设计\n" +
                "5. 行为面试题\n\n" +
                "请先问第一个问题。",
                position, company, skills);
    }
}
