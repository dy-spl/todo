package com.example.todo.controller;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.todo.entity.Todo;
import com.example.todo.service.TodoService;

@Controller
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    // TODO一覧表示
    @GetMapping("/todos")
    public String index(Model model, Authentication auth) {
        model.addAttribute(
                "todos",
                todoService.findAll(auth.getName()));
        return "todos";
    }

    // 新規登録画面
    @GetMapping("/todos/new")
    public String newTodo(Model model) {
        model.addAttribute("todo", new Todo());
        return "todo-form";
    }

    // 登録処理
    @PostMapping("/todos")
    public String create(
            @Valid @ModelAttribute("todo") Todo todo,
            BindingResult result,
            Authentication auth) {

        if (result.hasErrors()) {
            return "todo-form";
        }

        todoService.save(todo, auth.getName());
        return "redirect:/todos";
    }

    // 編集画面
    @GetMapping("/todos/{id}/edit")
    public String edit(
            @PathVariable Long id,
            Model model,
            Authentication auth) {

        model.addAttribute(
                "todo",
                todoService.findById(id, auth.getName()));

        return "todo-form";
    }

    // 更新処理
    @PostMapping("/todos/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("todo") Todo todo,
            BindingResult result,
            Authentication auth) {

        if (result.hasErrors()) {
            return "todo-form";
        }

        todoService.update(id, todo, auth.getName());
        return "redirect:/todos";
    }

    // 完了・未完了切り替え
    @PostMapping("/todos/{id}/toggle")
    public String toggle(
            @PathVariable Long id,
            Authentication auth) {

        todoService.toggleCompleted(id, auth.getName());
        return "redirect:/todos";
    }

    // 削除処理
    @PostMapping("/todos/{id}/delete")
    public String delete(
            @PathVariable Long id,
            Authentication auth) {

        todoService.delete(id, auth.getName());
        return "redirect:/todos";
    }
}