package com.placement.repository;

import com.placement.model.Assessment;
import com.placement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {
    List<Assessment> findByUserOrderByCreatedDateDesc(User user);
    Optional<Assessment> findTopByUserOrderByCreatedDateDesc(User user);
    List<Assessment> findAllByOrderByCreatedDateDesc();
    
    @Query("SELECT a FROM Assessment a WHERE " +
           "LOWER(a.studentName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.department) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.status) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "ORDER BY a.createdDate DESC")
    List<Assessment> searchAssessments(@Param("query") String query);

    @Query("SELECT AVG(a.placementScore) FROM Assessment a")
    Double getAveragePlacementScore();

    long countByStatus(String status);
}
