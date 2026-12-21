package com.example.todo.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.security.Principal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.todo.entity.Todo;
import com.example.todo.service.TodoService;

@ExtendWith(MockitoExtension.class)
class TodoControllerTest {

    @Mock
    private TodoService todoService;

    @Mock
    private Authentication auth;

    @InjectMocks
    private TodoController todoController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(todoController)
                .setViewResolvers((viewName, locale) -> {

                    if (viewName.startsWith("redirect:")) {
                        return new org.springframework.web.servlet.view.RedirectView(
                                viewName.substring("redirect:".length()));
                    }

                    return new org.springframework.web.servlet.View() {

                        @Override
                        public void render(
                                java.util.Map<String, ?> model,
                                jakarta.servlet.http.HttpServletRequest request,
                                jakarta.servlet.http.HttpServletResponse response) {
                        }
                    };
                })
                .build();
    }

 // Todo一覧表示
    @Test
    void Todo一覧を表示できる() throws Exception {

        when(auth.getName())
                .thenReturn("test@example.com");

        when(todoService.findAll("test@example.com"))
                .thenReturn(List.of(new Todo()));

        mockMvc.perform(get("/todos")
                .principal((Principal) auth))
                .andExpect(status().isOk())
                .andExpect(view().name("todos"))
                .andExpect(model().attributeExists("todos"));

        verify(todoService).findAll("test@example.com");
    }

    // 新規登録画面
    @Test
    void Todo新規登録画面を表示できる() throws Exception {

        mockMvc.perform(get("/todos/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("todo-form"))
                .andExpect(model().attributeExists("todo"));
    }

 // Todo登録
    @Test
    void Todoを登録できる() throws Exception {

        when(auth.getName())
                .thenReturn("test@example.com");

        mockMvc.perform(post("/todos")
                .principal((Principal) auth)
                .param("title", "テストタスク")
                .param("description", "テスト内容"))
                .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));

        verify(todoService).save(
                any(Todo.class),
                eq("test@example.com"));
    }

    // 編集画面
    @Test
    void Todo編集画面を表示できる() throws Exception {

        when(auth.getName())
                .thenReturn("test@example.com");

        Todo todo = new Todo();
        todo.setTitle("テストタスク");

        when(todoService.findById(1L, "test@example.com"))
                .thenReturn(todo);

        mockMvc.perform(get("/todos/1/edit")
                .principal((Principal) auth))
                .andExpect(status().isOk())
                .andExpect(view().name("todo-form"))
                .andExpect(model().attributeExists("todo"));

        verify(todoService).findById(
                1L, "test@example.com");
    }

    // Todo更新
    @Test
    void Todoを更新できる() throws Exception {

    		when(auth.getName()).thenReturn("test@example.com");
    		
        mockMvc.perform(post("/todos/1")
                .principal((Principal) auth)
                .param("title", "更新後のタスク")
                .param("description", "更新後の内容"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));

        verify(todoService).update(
                eq(1L),
                any(Todo.class),
                eq("test@example.com"));
    }

    // 完了状態変更
    @Test
    void Todoの完了状態を変更できる() throws Exception {

    		when(auth.getName()).thenReturn("test@example.com");
    	
        mockMvc.perform(post("/todos/1/toggle")
                .principal((Principal) auth))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));

        verify(todoService).toggleCompleted(
                1L, "test@example.com");
    }

    // Todo削除
    @Test
    void Todoを削除できる() throws Exception {

    	
    		when(auth.getName()).thenReturn("test@example.com");
    	
        mockMvc.perform(post("/todos/1/delete")
                .principal((Principal) auth))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));

        verify(todoService).delete(
                1L, "test@example.com");
    }
}
