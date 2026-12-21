
package com.example.todo.repository;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.example.todo.entity.User;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    // ユーザー登録
    @Test
    void ユーザーを登録できる() {
        User user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword("password");

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("test@example.com", savedUser.getEmail());
    }

    // メールアドレスで検索
    @Test
    void メールアドレスでユーザーを検索できる() {
        User user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword("password");

        userRepository.save(user);

        var result =
                userRepository.findByEmail("test@example.com");

        assertTrue(result.isPresent());
        assertEquals("テストユーザー", result.get().getName());
    }

    // 存在しないメールアドレス
    @Test
    void 存在しないメールアドレスでは検索できない() {
        var result =
                userRepository.findByEmail("none@example.com");

        assertTrue(result.isEmpty());
    }

    // メールアドレスの重複確認
    @Test
    void 登録済みメールアドレスを確認できる() {
        User user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword("password");

        userRepository.save(user);

        assertTrue(
                userRepository.existsByEmail("test@example.com"));
    }

    // 未登録メールアドレス
    @Test
    void 未登録メールアドレスはfalseになる() {
        assertFalse(
                userRepository.existsByEmail("none@example.com"));
    }
}
