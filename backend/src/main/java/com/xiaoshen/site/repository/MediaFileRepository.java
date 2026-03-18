package com.xiaoshen.site.repository;

import com.xiaoshen.site.entity.MediaFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface MediaFileRepository extends JpaRepository<MediaFile, Long> {

    List<MediaFile> findByIdIn(Collection<Long> ids);

    List<MediaFile> findByContentId(Long contentId);

    List<MediaFile> findByOwnerIdAndIdIn(Long ownerId, Collection<Long> ids);
}
