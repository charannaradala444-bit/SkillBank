package com.skillbank.repository;
import com.skillbank.entity.Skill;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface SkillRepository extends JpaRepository<Skill,Long> {
    List<Skill> findByTeacherIdOrderByIdDesc(Long teacherId);
    List<Skill> findAllByOrderByIdDesc();
    boolean existsByTeacherIdAndTitle(Long teacherId,String title);
    @Query("select s from Skill s where s.active=true and s.teacher.active=true and s.teacher.id<>:user and (:cat='' or s.category=:cat) and (lower(s.title) like :term or lower(s.description) like :term or lower(s.teacher.name) like :term) order by s.id desc")
    List<Skill> discover(@Param("user") Long user,@Param("cat") String category,@Param("term") String term);
    @Query("select s.teacher.id from Skill s where s.id=:id")
    Optional<Long> teacherId(@Param("id") Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Skill s where s.id=:id")
    Optional<Skill> lockById(@Param("id") Long id);
}
