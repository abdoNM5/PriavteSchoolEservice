package ma.ecole.api.repository;

import ma.ecole.api.dto.NotificationResponse;
import ma.ecole.api.entity.ParentNotification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ParentNotificationRepository extends JpaRepository<ParentNotification, Long> {
    @Modifying
    @Query("""
            update ParentNotification notice set notice.deliveredAt = :time
            where notice.deliveredAt is null and notice.queuedAt <= :time
            """)
    int deliverPending(@Param("time") Instant time);

    @Query("""
            select new ma.ecole.api.dto.NotificationResponse(
                notice.id, student.id, notice.kind, notice.title, notice.deliveredAt)
            from ParentNotification notice
            join notice.student student
            where notice.parent.id = :parentId
                and student.parent.id = :parentId
                and notice.deliveredAt is not null
            order by notice.deliveredAt desc, notice.id desc
            """)
    List<NotificationResponse> findInbox(@Param("parentId") Long parentId, Pageable limit);
}
