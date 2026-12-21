package com.example.todo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.todo.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // メールアドレスからユーザーを検索
    Optional<User> findByEmail(String email);

    // メールアドレスが既に登録されているか確認
    boolean existsByEmail(String email);

}
