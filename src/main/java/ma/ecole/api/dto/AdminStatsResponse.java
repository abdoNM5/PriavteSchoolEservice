package ma.ecole.api.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminStatsResponse {
    private long totalStudents;
    private long totalTeachers;
    private long totalParents;
    private long totalClassrooms;
}
