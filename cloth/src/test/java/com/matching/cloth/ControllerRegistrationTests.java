package com.matching.cloth;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.annotation.ClassPathBeanDefinitionScanner;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ControllerRegistrationTests {

    @Test
    void componentsAndRoutesRegisterWithoutConflictsAndKeepLegacyUrls() throws Exception {
        DefaultListableBeanFactory registry = new DefaultListableBeanFactory();
        new ClassPathBeanDefinitionScanner(registry).scan("com.matching.cloth");

        assertTrue(registry.containsBeanDefinition("colorTheoryService"));
        assertTrue(registry.containsBeanDefinition("legacyColorTheoryService"));

        List<Object> controllers = new ArrayList<>();
        for (String name : registry.getBeanDefinitionNames()) {
            String className = registry.getBeanDefinition(name).getBeanClassName();
            if (className == null) {
                continue;
            }
            Class<?> type = Class.forName(className);
            if (AnnotatedElementUtils.hasAnnotation(type, Controller.class)) {
                controllers.add(type.getDeclaredConstructor().newInstance());
            }
        }

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controllers.toArray()).build();
        mvc.perform(get("/list-item")).andExpect(redirectedUrl("/cloth/list"));
        mvc.perform(get("/add-item")).andExpect(redirectedUrl("/cloth/add"));
        mvc.perform(get("/matching-item")).andExpect(redirectedUrl("/api/matching/page"));
        mvc.perform(get("/dashboard")).andExpect(redirectedUrl("/admin/dashboard"));
        mvc.perform(get("/user-login")).andExpect(redirectedUrl("/user/login"));
        mvc.perform(get("/registration")).andExpect(redirectedUrl("/user/register"));
        mvc.perform(get("/logout")).andExpect(redirectedUrl("/user/logout"));
        mvc.perform(get("/check-username")).andExpect(forwardedUrl("/user/check-username"));
        mvc.perform(get("/check-email")).andExpect(forwardedUrl("/user/check-email"));
        mvc.perform(post("/registration")).andExpect(forwardedUrl("/user/register"));
        mvc.perform(post("/api/matching/match").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/matching/lucky-colors").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"good\":[]")))
                .andExpect(content().string(containsString("\"bad\":[]")));
    }
}
