package ma.ecole.api.repository;

import ma.ecole.api.entity.NotificationOutbox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface NotificationOutboxRepository extends JpaRepository<NotificationOutbox, UUID> {
    List<NotificationOutbox> findTop20ByPublishedAtIsNullOrderByCreatedAtAscIdAsc();

    @Modifying
    @Transactional
    @Query("""
            update NotificationOutbox event set event.publishedAt = :time
            where event.id = :id and event.publishedAt is null
            """)
    int markPublished(@Param("id") UUID id, @Param("time") Instant time);
}
