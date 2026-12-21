package com.campus.forum.config;

import com.campus.forum.model.Category;
import com.campus.forum.model.Role;
import com.campus.forum.model.User;
import com.campus.forum.repository.CategoryRepository;
import com.campus.forum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动时初始化管理员账号与默认板块
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.init.admin-username}")
    private String adminUsername;

    @Value("${app.init.admin-password}")
    private String adminPassword;

    public DataInitializer(UserRepository userRepository, CategoryRepository categoryRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.findByUsername(adminUsername).isEmpty()) {
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setNickname("管理员");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
        if (categoryRepository.count() == 0) {
            createCategory("学习交流", "课程学习、考试、考研等学习话题交流", 1);
            createCategory("校园生活", "校园新闻、社团活动、生活琐事", 2);
            createCategory("二手信息", "二手物品交易、求购信息", 3);
            createCategory("技术讨论", "编程、IT 与技术分享", 4);
        }
    }

    private void createCategory(String name, String desc, int order) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(desc);
        c.setSortOrder(order);
        categoryRepository.save(c);
    }
}
