package com.nefedov.file_storage.service;

import com.nefedov.file_storage.entity.PendingDeletion;
import com.nefedov.file_storage.repository.PendingDeletionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PendingDeletionService {

    private final PendingDeletionRepository pendingDeletionRepository;
    private final MinioService minioService;

    @Scheduled(fixedDelay = 15_000)
    public void delete() {
        for (PendingDeletion pendingDeletion : pendingDeletionRepository.findTop100ByOrderByIdAsc()) {
            minioService.delete(pendingDeletion.getObjectName());
            pendingDeletionRepository.deleteById(pendingDeletion.getId());
        }
    }
}
