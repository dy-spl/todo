
package com.example.todo;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.todo.entity.User;
import com.example.todo.repository.UserRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:securitytest;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // テスト前にユーザーを登録する
    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        User user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword(passwordEncoder.encode("password123"));

        userRepository.save(user);
    }

    // ① ログイン画面にアクセスできること
    @Test
    void loginPageTest() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    // ② ユーザー登録画面にアクセスできること
    @Test
    void registerPageTest() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    // ③ 未ログインではTodo画面にアクセスできないこと
    @Test
    void unauthenticatedAccessTest() throws Exception {
        mockMvc.perform(get("/todos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/login")));
    }

    // ④ 正しいメールアドレスとパスワードでログインできること
    @Test
    void loginSuccessTest() throws Exception {
        mockMvc.perform(post("/login")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .param("email", "test@example.com")
                .param("password", "password123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/todos")));
    }

    // ⑤ 間違ったパスワードではログインできないこと
    @Test
    void loginFailureTest() throws Exception {
        mockMvc.perform(post("/login")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .param("email", "test@example.com")
                .param("password", "wrongpassword"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/login?error")));
    }

    // ⑥ ログアウトできること
    @Test
    void logoutTest() throws Exception {

        // まずログインする
        MvcResult loginResult = mockMvc.perform(post("/login")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .param("email", "test@example.com")
                .param("password", "password123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        // ログイン後のセッションを取得する
        MockHttpSession session =
                (MockHttpSession) loginResult.getRequest().getSession(false);

        assertNotNull(session);

        // ログアウトする
        mockMvc.perform(post("/logout")
                .session(session)
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/login?logout")));

        // ログアウト後はTodo画面にアクセスできないこと
        mockMvc.perform(get("/todos").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/login")));
    }
}
