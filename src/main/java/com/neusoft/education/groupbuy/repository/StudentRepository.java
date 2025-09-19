package com.neusoft.education.groupbuy.repository;

import com.neusoft.education.groupbuy.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // 根据学号查找学生
    Optional<Student> findByStudentNumber(String studentNumber);

    // 根据姓名模糊查询
    List<Student> findByNameContainingIgnoreCase(String name);
    
    // 根据姓名或学号模糊搜索
    List<Student> findByNameContainingIgnoreCaseOrStudentNumberContainingIgnoreCase(String name, String studentNumber);

    // 根据专业查找学生
    List<Student> findByMajor(String major);

    // 根据班级查找学生
    List<Student> findByClassName(String className);

    // 根据年级查找学生
    List<Student> findByGrade(Integer grade);

    // 根据状态查找学生
    List<Student> findByStatus(Student.StudentStatus status);

    // 根据状态统计学生数量
    long countByStatus(Student.StudentStatus status);

    // 查找所有在读学生
    List<Student> findByStatusOrderByStudentNumberAsc(Student.StudentStatus status);

    // 复合查询：根据专业和班级查找
    List<Student> findByMajorAndClassName(String major, String className);

    // 复合查询：根据专业和年级查找
    List<Student> findByMajorAndGrade(String major, Integer grade);

    // 自定义查询：查找指定专业的在读学生数量
    @Query("SELECT COUNT(s) FROM Student s WHERE s.major = :major AND s.status = :status")
    long countByMajorAndStatus(@Param("major") String major, @Param("status") Student.StudentStatus status);

    // 自定义查询：查找指定年级的所有学生
    @Query("SELECT s FROM Student s WHERE s.grade = :grade ORDER BY s.className, s.studentNumber")
    List<Student> findStudentsByGradeOrderByClass(@Param("grade") Integer grade);

    // 检查学号是否已存在
    boolean existsByStudentNumber(String studentNumber);

    // 根据邮箱查找学生
    Optional<Student> findByEmail(String email);

    // 根据手机号查找学生
    Optional<Student> findByPhone(String phone);

    // 查找所有专业列表（去重）
    @Query("SELECT DISTINCT s.major FROM Student s ORDER BY s.major")
    List<String> findAllMajors();

    // 查找所有班级列表（去重）
    @Query("SELECT DISTINCT s.className FROM Student s ORDER BY s.className")
    List<String> findAllClasses();

    // 查找所有年级列表（去重）
    @Query("SELECT DISTINCT s.grade FROM Student s WHERE s.grade IS NOT NULL ORDER BY s.grade")
    List<Integer> findAllGrades();
}