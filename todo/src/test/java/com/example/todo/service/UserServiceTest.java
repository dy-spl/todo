package com.example.todo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.todo.entity.User;
import com.example.todo.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword("password123");
    }

    // ユーザー登録
    @Test
    void ユーザーを登録できる() {

        when(userRepository.existsByEmail(
                "test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        userService.register(user);

        assertEquals("encodedPassword",
                user.getPassword());

        verify(userRepository).save(user);
    }

    // パスワード暗号化
    @Test
    void パスワードが暗号化される() {

        when(userRepository.existsByEmail(
                "test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        userService.register(user);

        verify(passwordEncoder).encode("password123");

        assertNotEquals("password123",
                user.getPassword());
    }

    // メールアドレス重複
    @Test
    void 登録済みメールアドレスの場合は例外が発生する() {

        when(userRepository.existsByEmail(
                "test@example.com"))
                .thenReturn(true);

        IllegalArgumentException exception =
                assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.register(user)
                );

        assertEquals(
                "このメールアドレスはすでに登録されています。",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));

        verify(passwordEncoder, never()).encode(anyString());
    }
}
