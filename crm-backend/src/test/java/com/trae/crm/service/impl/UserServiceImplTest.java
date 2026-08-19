package com.trae.crm.service.impl;

import com.trae.crm.dto.LoginDTO;
import com.trae.crm.dto.RegisterDTO;
import com.trae.crm.entity.User;
import com.trae.crm.exception.BusinessException;
import com.trae.crm.mapper.UserMapper;
import com.trae.crm.util.JwtUtil;
import com.trae.crm.vo.LoginVO;
import com.trae.crm.vo.PermVO;
import com.trae.crm.vo.RegisterVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 用户注册服务单元测试。
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldRegisterAndEncryptPasswordWithMd5() {
        RegisterDTO registerDTO = createRegisterDTO();
        when(userMapper.countByEmail("new.user@example.com")).thenReturn(0L);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(9L);
            return 1;
        });

        RegisterVO result = userService.register(registerDTO);

        assertEquals(9L, result.getUserId());
        assertEquals("测试用户", result.getName());
        assertEquals("new.user@example.com", result.getEmail());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(userCaptor.capture());
        assertEquals("e10adc3949ba59abbe56e057f20f883e", userCaptor.getValue().getPassword());
    }

    @Test
    void shouldRejectDifferentPasswords() {
        RegisterDTO registerDTO = createRegisterDTO();
        registerDTO.setConfirmPassword("654321");

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> userService.register(registerDTO)
        );

        assertEquals("400", exception.getCode());
        assertEquals("两次输入的密码不一致", exception.getMessage());
        verifyNoInteractions(userMapper);
    }

    @Test
    void shouldRejectRegisteredEmail() {
        RegisterDTO registerDTO = createRegisterDTO();
        when(userMapper.countByEmail("new.user@example.com")).thenReturn(1L);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> userService.register(registerDTO)
        );

        assertEquals("500", exception.getCode());
        assertEquals("该邮箱已注册", exception.getMessage());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void shouldUseUniqueIndexAsConcurrentRegistrationFallback() {
        RegisterDTO registerDTO = createRegisterDTO();
        when(userMapper.countByEmail("new.user@example.com")).thenReturn(0L);
        when(userMapper.insert(any(User.class)))
                .thenThrow(new DuplicateKeyException("Duplicate entry"));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> userService.register(registerDTO)
        );

        assertEquals("500", exception.getCode());
        assertEquals("该邮箱已注册", exception.getMessage());
    }

    @Test
    void shouldLoginAndReturnTokenUserInfoAndPermissions() {
        LoginDTO loginDTO = createLoginDTO();
        User user = User.builder()
                .id(8L)
                .name("销售用户")
                .email("sales@example.com")
                .password("e10adc3949ba59abbe56e057f20f883e")
                .company("测试科技")
                .phone("13800138000")
                .build();
        List<PermVO> permissions = List.of(new PermVO("客户查看", "/api/customers"));

        when(userMapper.selectByEmail("sales@example.com")).thenReturn(user);
        when(userMapper.selectRoleIdsByUserId(8L)).thenReturn(List.of(2L));
        when(userMapper.selectPermUrlsByRoleIds(List.of(2L))).thenReturn(permissions);
        when(jwtUtil.generateToken(8L, "sales@example.com")).thenReturn("jwt-token");

        LoginVO result = userService.login(loginDTO);

        assertEquals("jwt-token", result.getToken());
        assertEquals(8L, result.getUserId());
        assertEquals("销售用户", result.getName());
        assertEquals(permissions, result.getPerms());
    }

    @Test
    void shouldRejectLoginWithUnknownEmailOrWrongPassword() {
        LoginDTO loginDTO = createLoginDTO();
        when(userMapper.selectByEmail("sales@example.com")).thenReturn(null);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> userService.login(loginDTO)
        );

        assertEquals("500", exception.getCode());
        assertEquals("邮箱或密码错误", exception.getMessage());
        verifyNoInteractions(jwtUtil);
    }

    private RegisterDTO createRegisterDTO() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setName(" 测试用户 ");
        registerDTO.setEmail("New.User@Example.com");
        registerDTO.setCompany("测试科技有限公司");
        registerDTO.setPhone("13800138000");
        registerDTO.setPassword("123456");
        registerDTO.setConfirmPassword("123456");
        return registerDTO;
    }

    private LoginDTO createLoginDTO() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setEmail(" Sales@Example.com ");
        loginDTO.setPassword("123456");
        return loginDTO;
    }
}
