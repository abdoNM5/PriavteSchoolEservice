package ma.ecole.api.repository;

import ma.ecole.api.dto.NotificationResponse;
import ma.ecole.api.entity.ParentNotification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ParentNotificationRepository extends JpaRepository<ParentNotification, UUID> {
    @Query("""
            select new ma.ecole.api.dto.NotificationResponse(
                notice.eventId, notice.studentId, notice.kind, notice.title, notice.deliveredAt)
            from ParentNotification notice
            join Student student on student.id = notice.studentId
            where notice.parentId = :parentId and student.parent.id = :parentId
            order by notice.deliveredAt desc, notice.eventId desc
            """)
    List<NotificationResponse> findInbox(@Param("parentId") Long parentId, Pageable limit);
}
