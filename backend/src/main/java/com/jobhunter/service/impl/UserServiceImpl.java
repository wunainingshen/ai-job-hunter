package com.jobhunter.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jobhunter.common.BusinessException;
import com.jobhunter.dto.LoginRequest;
import com.jobhunter.dto.PasswordUpdateRequest;
import com.jobhunter.dto.RegisterRequest;
import com.jobhunter.entity.User;
import com.jobhunter.mapper.UserMapper;
import com.jobhunter.security.JwtUtils;
import com.jobhunter.service.UserService;
import com.jobhunter.vo.LoginVO;
import com.jobhunter.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";
    private static final long TOKEN_EXPIRE_HOURS = 24;

    @Override
    @Transactional
    public UserVO register(RegisterRequest request) {
        // 检查用户名是否已存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setEducation(request.getEducation());
        user.setSchool(request.getSchool());
        user.setMajor(request.getMajor());
        user.setSkillsJson("[]");

        userMapper.insert(user);
        log.info("用户注册成功: {}", user.getUsername());

        return convertToVO(user);
    }

    @Override
    public LoginVO login(LoginRequest request) {
        User user = getByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 生成Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUser(convertToVO(user));

        log.info("用户登录成功: {}", user.getUsername());
        return loginVO;
    }

    @Override
    public void logout(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        // 将Token加入黑名单
        String blacklistKey = TOKEN_BLACKLIST_PREFIX + token;
        redisTemplate.opsForValue().set(blacklistKey, "1", TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        log.info("用户登出成功");
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToVO(user);
    }

    @Override
    @Transactional
    public UserVO updateUser(Long userId, UserVO userVO) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (userVO.getEmail() != null) user.setEmail(userVO.getEmail());
        if (userVO.getPhone() != null) user.setPhone(userVO.getPhone());
        if (userVO.getEducation() != null) user.setEducation(userVO.getEducation());
        if (userVO.getSchool() != null) user.setSchool(userVO.getSchool());
        if (userVO.getMajor() != null) user.setMajor(userVO.getMajor());
        if (userVO.getSkills() != null) user.setSkillsJson(JSON.toJSONString(userVO.getSkills()));

        userMapper.updateById(user);
        return convertToVO(user);
    }

    @Override
    public void updatePassword(Long userId, PasswordUpdateRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new BusinessException("原密码错误");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public void updateSkills(Long userId, String skillsJson) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setSkillsJson(skillsJson);
        userMapper.updateById(user);
    }

    @Override
    public User getByUsername(String username) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setEducation(user.getEducation());
        vo.setSchool(user.getSchool());
        vo.setMajor(user.getMajor());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setCreatedAt(user.getCreatedAt());

        if (user.getSkillsJson() != null) {
            try {
                vo.setSkills(JSONArray.parseArray(user.getSkillsJson(), String.class));
            } catch (Exception e) {
                vo.setSkills(null);
            }
        }

        return vo;
    }
}
