package com.nefedov.file_storage.repository;

import com.nefedov.file_storage.entity.PendingDeletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PendingDeletionRepository extends JpaRepository<PendingDeletion, Long> {

    List<PendingDeletion> findTop100ByOrderByIdAsc();
}
