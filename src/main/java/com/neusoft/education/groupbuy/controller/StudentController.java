package com.neusoft.education.groupbuy.controller;

import com.neusoft.education.groupbuy.entity.Student;
import com.neusoft.education.groupbuy.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    // 获取所有学生（支持分页）
    @GetMapping
    public ResponseEntity<?> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "studentNumber") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        
        try {
            Sort sort = sortDirection.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            
            Page<Student> studentPage = studentRepository.findAll(PageRequest.of(page, size, sort));
            
            return ResponseEntity.ok(Map.of(
                "students", studentPage.getContent(),
                "totalElements", studentPage.getTotalElements(),
                "totalPages", studentPage.getTotalPages(),
                "currentPage", page,
                "size", size
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "获取学生列表失败: " + e.getMessage()));
        }
    }

    // 根据ID获取学生
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        try {
            Optional<Student> student = studentRepository.findById(id);
            if (student.isPresent()) {
                return ResponseEntity.ok(student.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "获取学生信息失败: " + e.getMessage()));
        }
    }

    // 添加新学生
    @PostMapping
    public ResponseEntity<?> createStudent(@Valid @RequestBody Student student) {
        try {
            // 检查学号是否已存在
            if (studentRepository.existsByStudentNumber(student.getStudentNumber())) {
                return ResponseEntity.badRequest().body(Map.of("error", "学号已存在: " + student.getStudentNumber()));
            }
            
            Student savedStudent = studentRepository.save(student);
            return ResponseEntity.ok(savedStudent);
        } catch (Exception e) {
            String errorMessage = "创建学生失败";
            if (e.getMessage().contains("性别")) {
                errorMessage = "请选择性别";
            } else if (e.getMessage().contains("名称")) {
                errorMessage = "请输入姓名";
            } else if (e.getMessage().contains("学号")) {
                errorMessage = "请输入学号";
            }
            return ResponseEntity.badRequest().body(Map.of("error", errorMessage + ": " + e.getMessage()));
        }
    }

    // 更新学生信息
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @Valid @RequestBody Student studentDetails) {
        try {
            Optional<Student> optionalStudent = studentRepository.findById(id);
            if (!optionalStudent.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            Student student = optionalStudent.get();
            
            // 检查学号是否被其他学生使用
            if (!student.getStudentNumber().equals(studentDetails.getStudentNumber())) {
                if (studentRepository.existsByStudentNumber(studentDetails.getStudentNumber())) {
                    return ResponseEntity.badRequest().body(Map.of("error", "学号已被其他学生使用: " + studentDetails.getStudentNumber()));
                }
            }

            // 更新学生信息
            student.setStudentNumber(studentDetails.getStudentNumber());
            student.setName(studentDetails.getName());
            student.setGender(studentDetails.getGender());
            student.setBirthDate(studentDetails.getBirthDate());
            student.setMajor(studentDetails.getMajor());
            student.setClassName(studentDetails.getClassName());
            student.setGrade(studentDetails.getGrade());
            student.setEmail(studentDetails.getEmail());
            student.setPhone(studentDetails.getPhone());
            student.setAddress(studentDetails.getAddress());
            student.setAvatarUrl(studentDetails.getAvatarUrl());
            student.setStatus(studentDetails.getStatus());
            student.setRemarks(studentDetails.getRemarks());

            Student updatedStudent = studentRepository.save(student);
            return ResponseEntity.ok(updatedStudent);
        } catch (Exception e) {
            String errorMessage = "更新学生信息失败";
            if (e.getMessage().contains("性别")) {
                errorMessage = "请选择性别";
            }
            return ResponseEntity.badRequest().body(Map.of("error", errorMessage + ": " + e.getMessage()));
        }
    }

    // 删除学生
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            if (!studentRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            
            studentRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "学生删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "删除学生失败: " + e.getMessage()));
        }
    }

    // 根据学号查找学生
    @GetMapping("/by-number/{studentNumber}")
    public ResponseEntity<?> getStudentByNumber(@PathVariable String studentNumber) {
        try {
            Optional<Student> student = studentRepository.findByStudentNumber(studentNumber);
            if (student.isPresent()) {
                return ResponseEntity.ok(student.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "查找学生失败: " + e.getMessage()));
        }
    }

    // 根据姓名或学号模糊搜索学生
    @GetMapping("/search")
    public ResponseEntity<?> searchStudents(@RequestParam String keyword) {
        try {
            List<Student> students = studentRepository.findByNameContainingIgnoreCaseOrStudentNumberContainingIgnoreCase(keyword, keyword);
            return ResponseEntity.ok(Map.of("students", students));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "搜索学生失败: " + e.getMessage()));
        }
    }

    // 根据专业获取学生列表
    @GetMapping("/by-major/{major}")
    public ResponseEntity<?> getStudentsByMajor(@PathVariable String major) {
        try {
            List<Student> students = studentRepository.findByMajor(major);
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "获取专业学生列表失败: " + e.getMessage()));
        }
    }

    // 根据班级获取学生列表
    @GetMapping("/by-class/{className}")
    public ResponseEntity<?> getStudentsByClass(@PathVariable String className) {
        try {
            List<Student> students = studentRepository.findByClassName(className);
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "获取班级学生列表失败: " + e.getMessage()));
        }
    }

    // 根据年级获取学生列表
    @GetMapping("/by-grade/{grade}")
    public ResponseEntity<?> getStudentsByGrade(@PathVariable Integer grade) {
        try {
            List<Student> students = studentRepository.findStudentsByGradeOrderByClass(grade);
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "获取年级学生列表失败: " + e.getMessage()));
        }
    }

    // 获取所有专业列表
    @GetMapping("/majors")
    public ResponseEntity<?> getAllMajors() {
        try {
            List<String> majors = studentRepository.findAllMajors();
            return ResponseEntity.ok(majors);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "获取专业列表失败: " + e.getMessage()));
        }
    }

    // 获取所有班级列表
    @GetMapping("/classes")
    public ResponseEntity<?> getAllClasses() {
        try {
            List<String> classes = studentRepository.findAllClasses();
            return ResponseEntity.ok(classes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "获取班级列表失败: " + e.getMessage()));
        }
    }

    // 获取所有年级列表
    @GetMapping("/grades")
    public ResponseEntity<?> getAllGrades() {
        try {
            List<Integer> grades = studentRepository.findAllGrades();
            return ResponseEntity.ok(grades);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "获取年级列表失败: " + e.getMessage()));
        }
    }

    // 获取学生统计信息
    @GetMapping("/statistics")
    public ResponseEntity<?> getStudentStatistics() {
        try {
            long totalStudents = studentRepository.count();
            long activeStudents = studentRepository.countByStatus(Student.StudentStatus.ACTIVE);
            List<String> majors = studentRepository.findAllMajors();
            List<Integer> grades = studentRepository.findAllGrades();
            
            return ResponseEntity.ok(Map.of(
                "totalStudents", totalStudents,
                "majorCount", majors.size(),
                "gradeCount", grades.size(),
                "majors", majors,
                "grades", grades
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "获取统计信息失败: " + e.getMessage()));
        }
    }

    // 批量删除学生
    @DeleteMapping("/batch")
    public ResponseEntity<?> deleteStudentsBatch(@RequestBody List<Long> studentIds) {
        try {
            int deletedCount = 0;
            for (Long id : studentIds) {
                if (studentRepository.existsById(id)) {
                    studentRepository.deleteById(id);
                    deletedCount++;
                }
            }
            return ResponseEntity.ok(Map.of(
                "message", "批量删除完成",
                "deletedCount", deletedCount,
                "totalRequested", studentIds.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "批量删除失败: " + e.getMessage()));
        }
    }
}