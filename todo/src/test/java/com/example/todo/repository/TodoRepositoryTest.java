package com.example.todo.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.example.todo.entity.Todo;
import com.example.todo.entity.User;

@DataJpaTest
class TodoRepositoryTest {

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private UserRepository userRepository;

    // Todo登録
    @Test
    void Todoを登録できる() {
        User user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword("password");

        user = userRepository.save(user);

        Todo todo = new Todo();
        todo.setTitle("テストタスク");
        todo.setUser(user);

        Todo savedTodo = todoRepository.save(todo);

        assertNotNull(savedTodo.getId());
        assertEquals("テストタスク", savedTodo.getTitle());
    }

    // ログインユーザーのTodo一覧取得
    @Test
    void ユーザーごとのTodo一覧を取得できる() {
        User user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword("password");

        user = userRepository.save(user);

        Todo todo = new Todo();
        todo.setTitle("テストタスク");
        todo.setUser(user);

        todoRepository.save(todo);

        List<Todo> result =
                todoRepository.findByUser_EmailAndDeletedFalse(
                        "test@example.com");

        assertEquals(1, result.size());
        assertEquals("テストタスク", result.get(0).getTitle());
    }

    // IDとメールアドレスでTodo検索
    @Test
    void ユーザーとTodoIDを指定して検索できる() {
        User user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword("password");

        user = userRepository.save(user);

        Todo todo = new Todo();
        todo.setTitle("テストタスク");
        todo.setUser(user);

        todo = todoRepository.save(todo);

        Optional<Todo> result =
                todoRepository.findByIdAndUser_EmailAndDeletedFalse(
                        todo.getId(), "test@example.com");

        assertTrue(result.isPresent());
        assertEquals("テストタスク", result.get().getTitle());
    }

    // 他のユーザーのTodoは取得できない
    @Test
    void 他のユーザーのTodoは取得できない() {
        User user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword("password");

        user = userRepository.save(user);

        Todo todo = new Todo();
        todo.setTitle("テストタスク");
        todo.setUser(user);

        todo = todoRepository.save(todo);

        Optional<Todo> result =
                todoRepository.findByIdAndUser_EmailAndDeletedFalse(
                        todo.getId(), "other@example.com");

        assertTrue(result.isEmpty());
    }

    // 削除済みTodoは一覧に表示されない
    @Test
    void 削除済みTodoは一覧に表示されない() {
        User user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword("password");

        user = userRepository.save(user);

        Todo todo = new Todo();
        todo.setTitle("削除済みタスク");
        todo.setUser(user);
        todo.setDeleted(true);

        todoRepository.save(todo);

        List<Todo> result =
                todoRepository.findByUser_EmailAndDeletedFalse(
                        "test@example.com");

        assertTrue(result.isEmpty());
    }
}
