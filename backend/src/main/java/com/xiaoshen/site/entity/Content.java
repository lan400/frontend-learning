package com.xiaoshen.site.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "contents")
public class Content extends BaseEntity {

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 300)
    private String summary;

    @Column(length = 255)
    private String coverImage;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String htmlContent;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String plainText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ContentVisibility visibility = ContentVisibility.PUBLIC;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id")
    private UserAccount author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToMany(cascade = {CascadeType.MERGE})
    @JoinTable(
            name = "content_tags",
            joinColumns = @JoinColumn(name = "content_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    @Column(nullable = false)
    private Long viewCount = 0L;

    @Column(nullable = false)
    private Long likeCount = 0L;

    @Column(nullable = false)
    private Long favoriteCount = 0L;

    @Column(nullable = false)
    private Long commentCount = 0L;

    private LocalDateTime publishedAt;
}
