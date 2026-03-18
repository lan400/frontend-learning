package com.xiaoshen.site.repository;

import com.xiaoshen.site.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long>, JpaSpecificationExecutor<Category> {

    List<Category> findByEnabledTrueOrderBySortOrderAscIdDesc();

    List<Category> findAllByOrderBySortOrderAscIdDesc();

    Optional<Category> findByName(String name);
}
