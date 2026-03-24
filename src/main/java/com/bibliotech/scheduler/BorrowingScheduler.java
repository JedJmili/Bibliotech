package com.bibliotech.scheduler;

import com.bibliotech.model.entity.Borrowing;
import com.bibliotech.model.enums.BorrowingStatus;
import com.bibliotech.repository.BorrowingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BorrowingScheduler {

    private static final int LOAN_DURATION_DAYS = 14;
    private final BorrowingRepository borrowingRepository;

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void checkOverdueBorrowings() {
        log.info("=== Vérification des emprunts en retard ===");

        LocalDateTime overdueThreshold = LocalDateTime.now().minusDays(LOAN_DURATION_DAYS);

        List<Borrowing> overdueBorrowings = borrowingRepository
                .findByStatusAndBorrowDateBefore(BorrowingStatus.ONGOING, overdueThreshold);

        if (overdueBorrowings.isEmpty()) {
            log.info("Aucun emprunt en retard trouvé.");
            return;
        }

        for (Borrowing borrowing : overdueBorrowings) {
            borrowing.setStatus(BorrowingStatus.OVERDUE);
            log.warn("Emprunt ID {} marqué comme OVERDUE - Livre: '{}', Utilisateur: '{}'",
                    borrowing.getId(),
                    borrowing.getBook().getTitle(),
                    borrowing.getUser().getUsername());
        }

        borrowingRepository.saveAll(overdueBorrowings);
        log.info("{} emprunt(s) marqué(s) comme en retard.", overdueBorrowings.size());
    }
}
