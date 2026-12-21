package com.example.todo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.todo.entity.Todo;
import com.example.todo.entity.User;
import com.example.todo.repository.TodoRepository;
import com.example.todo.repository.UserRepository;

@Service
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    public TodoService(
            TodoRepository todoRepository,
            UserRepository userRepository) {
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
    }

    // TODO一覧取得
    public List<Todo> findAll(String email) {
        return todoRepository.findByUser_EmailAndDeletedFalse(email);
    }

    // TODO取得
    public Todo findById(Long id, String email) {
        return todoRepository
                .findByIdAndUser_EmailAndDeletedFalse(id, email)
                .orElseThrow(() ->
                    new IllegalArgumentException("TODOが見つかりません"));
    }

    // TODO登録
    public void save(Todo todo, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException("ユーザーが見つかりません"));

        todo.setUser(user);
        todoRepository.save(todo);
    }

    // TODO更新
    public void update(Long id, Todo formTodo, String email) {
        Todo todo = findById(id, email);

        todo.setTitle(formTodo.getTitle());
        todo.setDescription(formTodo.getDescription());
        todo.setDueDate(formTodo.getDueDate());
        todo.setCompleted(formTodo.isCompleted());

        todoRepository.save(todo);
    }

    // 論理削除
    public void delete(Long id, String email) {
        Todo todo = findById(id, email);
        todo.setDeleted(true);
        todoRepository.save(todo);
    }

    // 完了状態変更
    public void toggleCompleted(Long id, String email) {
        Todo todo = findById(id, email);
        todo.setCompleted(!todo.isCompleted());
        todoRepository.save(todo);
    }
}