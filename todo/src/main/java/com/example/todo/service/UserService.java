package com.example.todo.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.todo.entity.User;
import com.example.todo.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ユーザー登録
    public void register(User user) {

        // メールアドレスが登録済みか確認
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException(
                    "このメールアドレスはすでに登録されています。");
        }

        // パスワードを暗号化
        String encodedPassword =
                passwordEncoder.encode(user.getPassword());

        user.setPassword(encodedPassword);

        // データベースに保存
        userRepository.save(user);
    }
}