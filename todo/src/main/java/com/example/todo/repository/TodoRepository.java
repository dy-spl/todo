package com.example.todo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.todo.entity.Todo;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    // ログインユーザーのTODO一覧
    List<Todo> findByUser_EmailAndDeletedFalse(String email);

    // ログインユーザーのTODOをIDで検索
    Optional<Todo> findByIdAndUser_EmailAndDeletedFalse(
            Long id, String email);
}