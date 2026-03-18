package com.xiaoshen.site.service;

import com.xiaoshen.site.entity.Category;
import com.xiaoshen.site.entity.Content;
import com.xiaoshen.site.entity.ContentVisibility;
import com.xiaoshen.site.entity.RoleType;
import com.xiaoshen.site.entity.Tag;
import com.xiaoshen.site.entity.UserAccount;
import com.xiaoshen.site.entity.UserStatus;
import com.xiaoshen.site.repository.CategoryRepository;
import com.xiaoshen.site.repository.ContentRepository;
import com.xiaoshen.site.repository.TagRepository;
import com.xiaoshen.site.repository.UserAccountRepository;
import org.jsoup.Jsoup;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;
    private final CategoryRepository categoryRepository;
    private final ContentRepository contentRepository;
    private final TagRepository tagRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserAccountRepository userAccountRepository,
                           CategoryRepository categoryRepository,
                           ContentRepository contentRepository,
                           TagRepository tagRepository,
                           PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.categoryRepository = categoryRepository;
        this.contentRepository = contentRepository;
        this.tagRepository = tagRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        UserAccount admin = userAccountRepository.findByUsername("admin").orElseGet(() -> {
            UserAccount userAccount = new UserAccount();
            userAccount.setUsername("admin");
            userAccount.setNickname("小沈");
            userAccount.setPassword(passwordEncoder.encode("Admin@123"));
            userAccount.setRole(RoleType.ADMIN);
            userAccount.setStatus(UserStatus.ACTIVE);
            userAccount.setBio("这里会记录日常、旅行、影像和那些想留下来的生活碎片。");
            userAccount.setAvatarUrl("https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=500&q=80");
            return userAccountRepository.save(userAccount);
        });

        userAccountRepository.findByUsername("xiaoshen").orElseGet(() -> {
            UserAccount userAccount = new UserAccount();
            userAccount.setUsername("xiaoshen");
            userAccount.setNickname("小沈的朋友");
            userAccount.setPassword(passwordEncoder.encode("User@123"));
            userAccount.setRole(RoleType.USER);
            userAccount.setStatus(UserStatus.ACTIVE);
            userAccount.setBio("示例普通用户账号。");
            return userAccountRepository.save(userAccount);
        });

        if (categoryRepository.count() == 0) {
            List<String> names = List.of("日常", "旅行", "影像", "收藏夹");
            for (int index = 0; index < names.size(); index++) {
                Category category = new Category();
                category.setName(names.get(index));
                category.setDescription("关于" + names.get(index) + "的内容记录");
                category.setSortOrder(index + 1);
                category.setEnabled(true);
                categoryRepository.save(category);
            }
        }

        if (contentRepository.count() == 0) {
            Category category = categoryRepository.findAllByOrderBySortOrderAscIdDesc().get(0);
            Tag tagA = getOrCreateTag("欢迎");
            Tag tagB = getOrCreateTag("生活");

            String html = """
                    <h2>欢迎来到小沈的网页</h2>
                    <p>这里用来记录生活中的文字、照片和视频片段。公开内容会展示在首页和列表页里，登录后可以进入个人中心继续编辑自己的记录。</p>
                    <p>你可以上传图片、视频，写下当天的感受，也可以把暂时不想公开的内容存成私密或草稿。</p>
                    """;

            Content content = new Content();
            content.setAuthor(admin);
            content.setCategory(category);
            content.setTitle("第一篇欢迎内容");
            content.setSummary("这是一条默认示例内容，用来帮助你快速预览前后台页面。");
            content.setHtmlContent(html);
            content.setPlainText(Jsoup.parse(html).text());
            content.setVisibility(ContentVisibility.PUBLIC);
            content.setPublishedAt(LocalDateTime.now());
            content.setViewCount(0L);
            content.setLikeCount(0L);
            content.setFavoriteCount(0L);
            content.setCommentCount(0L);
            content.setTags(new LinkedHashSet<>(List.of(tagA, tagB)));
            contentRepository.save(content);
        }
    }

    private Tag getOrCreateTag(String name) {
        return tagRepository.findByNameIn(List.of(name))
                .stream()
                .findFirst()
                .orElseGet(() -> {
                    Tag tag = new Tag();
                    tag.setName(name);
                    return tagRepository.save(tag);
                });
    }
}
