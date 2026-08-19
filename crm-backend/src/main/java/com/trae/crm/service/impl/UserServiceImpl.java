package com.trae.crm.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.digest.MD5;
import com.trae.crm.dto.LoginDTO;
import com.trae.crm.dto.RegisterDTO;
import com.trae.crm.entity.User;
import com.trae.crm.exception.BusinessException;
import com.trae.crm.mapper.UserMapper;
import com.trae.crm.service.UserService;
import com.trae.crm.util.JwtUtil;
import com.trae.crm.vo.LoginVO;
import com.trae.crm.vo.PermVO;
import com.trae.crm.vo.RegisterVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.List;

/**
 * 用户注册与登录服务实现。
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    /**
     * 校验注册信息，使用 MD5 保存密码，并依赖 users.email 唯一索引兜底并发注册。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RegisterVO register(RegisterDTO registerDTO) {
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("400", "两次输入的密码不一致");
        }

        String normalizedEmail = registerDTO.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userMapper.countByEmail(normalizedEmail) > 0) {
            throw new BusinessException("500", "该邮箱已注册");
        }

        User user = User.builder()
                .name(registerDTO.getName().trim())
                .email(normalizedEmail)
                .phone(registerDTO.getPhone().trim())
                .company(registerDTO.getCompany().trim())
                .password(DigestUtil.md5Hex(registerDTO.getPassword()))
                .build();

        try {
            int affectedRows = userMapper.insert(user);
            if (affectedRows != 1) {
                throw new BusinessException("500", "注册失败，请稍后重试");
            }
        } catch (DuplicateKeyException exception) {
            // 预查询不能完全规避并发注册，数据库唯一索引是最终一致性保障。
            throw new BusinessException("500", "该邮箱已注册");
        }

        return new RegisterVO(user.getId(), user.getName(), user.getEmail());
    }

    /**
     * 登录时统一返回模糊错误信息，避免泄露邮箱是否已注册。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO login(LoginDTO loginDTO) {
        String normalizedEmail = loginDTO.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userMapper.selectByEmail(normalizedEmail);
        String encryptedPassword = MD5.create().digestHex(loginDTO.getPassword());

        if (user == null || !encryptedPassword.equalsIgnoreCase(user.getPassword())) {
            throw new BusinessException("500", "邮箱或密码错误");
        }

        List<Long> roleIds = userMapper.selectRoleIdsByUserId(user.getId());
        List<PermVO> perms = roleIds.isEmpty()
                ? List.of()
                : userMapper.selectPermUrlsByRoleIds(roleIds);
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());

        return new LoginVO(
                token,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCompany(),
                user.getPhone(),
                perms
        );
    }
}
