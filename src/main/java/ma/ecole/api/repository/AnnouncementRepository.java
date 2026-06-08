package ma.ecole.api.repository;

import ma.ecole.api.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByClassroomId(Long classroomId);
    List<Announcement> findByClassroomIdOrClassroomIsNull(Long classroomId);
}
