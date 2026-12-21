package com.example.todo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.todo.entity.Todo;
import com.example.todo.entity.User;
import com.example.todo.repository.TodoRepository;
import com.example.todo.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TodoService todoService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("test@example.com");
    }

    // Todo一覧取得
    @Test
    void Todo一覧を取得できる() {
        Todo todo = new Todo();
        todo.setTitle("テストタスク");

        when(todoRepository.findByUser_EmailAndDeletedFalse(
                "test@example.com"))
                .thenReturn(List.of(todo));

        List<Todo> result =
                todoService.findAll("test@example.com");

        assertEquals(1, result.size());
        assertEquals("テストタスク", result.get(0).getTitle());
    }

    // Todo登録
    @Test
    void Todoを登録できる() {
        Todo todo = new Todo();

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        todoService.save(todo, "test@example.com");

        assertEquals(user, todo.getUser());
        verify(todoRepository).save(todo);
    }

    // Todoが見つからない場合
    @Test
    void 存在しないTodoを取得すると例外が発生する() {
        when(todoRepository
                .findByIdAndUser_EmailAndDeletedFalse(
                        1L, "test@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> todoService.findById(
                        1L, "test@example.com"));
    }

    // Todo論理削除
    @Test
    void Todoを論理削除できる() {
        Todo todo = new Todo();

        when(todoRepository
                .findByIdAndUser_EmailAndDeletedFalse(
                        1L, "test@example.com"))
                .thenReturn(Optional.of(todo));

        todoService.delete(1L, "test@example.com");

        assertTrue(todo.isDeleted());
        verify(todoRepository).save(todo);
    }

    // Todo完了状態変更
    @Test
    void Todoの完了状態を変更できる() {
        Todo todo = new Todo();

        when(todoRepository
                .findByIdAndUser_EmailAndDeletedFalse(
                        1L, "test@example.com"))
                .thenReturn(Optional.of(todo));

        todoService.toggleCompleted(
                1L, "test@example.com");

        assertTrue(todo.isCompleted());
        verify(todoRepository).save(todo);
    }
}
