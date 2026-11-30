package com.nefedov.file_storage.repository;

import com.nefedov.file_storage.entity.PendingDeletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PendingDeletionRepository extends JpaRepository<PendingDeletion, Long> {
}
