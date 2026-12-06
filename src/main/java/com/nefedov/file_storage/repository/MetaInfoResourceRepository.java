package com.nefedov.file_storage.repository;

import com.nefedov.file_storage.entity.MetaInfoResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface MetaInfoResourceRepository extends JpaRepository<MetaInfoResource, Long> {

    @Modifying
    @Query("""
            DELETE FROM MetaInfoResource m
            WHERE m.owner.id = :userId
              AND m.currentName = :path
            """)
    void deleteByCurrentName(@Param("userId") Long userId,
                             @Param("path") String path);

    Optional<MetaInfoResource> findByOwnerIdAndCurrentName(Long userId, String path);

    //TODO: много лишнего выдает
    @Query("""
            SELECT m
            FROM MetaInfoResource m
            WHERE m.owner.id = :userId
              AND LOWER(m.currentName) LIKE LOWER(CONCAT('%', :path, '%'))
            ORDER BY m.currentName ASC
            """)
    List<MetaInfoResource> searchByOwnerIdAndPath(@Param("userId") Long userId,
                                                  @Param("path") String path);

    @Query("""
            SELECT m
            FROM MetaInfoResource m
            WHERE m.owner.id = :userId
              AND m.currentName LIKE CONCAT(:path, '%')
            ORDER BY m.currentName ASC
            """)
    List<MetaInfoResource> findDirectoryContentsRecursive(@Param("userId") Long userId,
                                                          @Param("path") String path);

    @Query("""
            SELECT m
            FROM MetaInfoResource m
            WHERE m.owner.id = :userId
              AND m.currentName <> :path
              AND (
                  (:path = '' AND m.currentName NOT LIKE '%/_%')
                  OR
                  (:path <> '' AND m.currentName LIKE CONCAT(:path, '%')
                      AND m.currentName NOT LIKE CONCAT(:path, '%/_%'))
              )
            """)
    List<MetaInfoResource> findByDirectory(@Param("userId") Long userId,
                                           @Param("path") String path);

    @Query("""
            SELECT m
            FROM MetaInfoResource m
            WHERE m.owner.id = :userId
            AND m.currentName in :paths
            """)
    List<MetaInfoResource> findExists(@Param("userId") Long userId,
                                      @Param("paths") Collection<String> paths);
}
