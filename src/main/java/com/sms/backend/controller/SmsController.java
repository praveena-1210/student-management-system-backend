package com.sms.backend.controller;

import com.sms.backend.entity.*;
import com.sms.backend.repository.*;
import com.sms.backend.dto.NewStudentRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class SmsController {

    @Autowired private UserRepository userRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private AttendanceRepository attendanceRepository;
    @Autowired private ResultRepository resultRepository;
    @Autowired private CourseRepository courseRepository;

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody User loginUser) {
        Optional<User> user = userRepository.findByUsername(loginUser.getUsername());
        if (user.isPresent() && user.get().getPassword().equals(loginUser.getPassword())) {
            return ResponseEntity.ok(user.get());
        }
        return ResponseEntity.status(401).body(Map.of("message", "Invalid credentials"));
    }

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody User newUser) {
        if (userRepository.findByUsername(newUser.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username already exists"));
        }
        newUser.setRole("STUDENT");
        User savedUser = userRepository.save(newUser);
        
        StudentProfile profile = new StudentProfile();
        profile.setUser(savedUser);
        profile.setFullName(newUser.getUsername());
        studentProfileRepository.save(profile);
        
        return ResponseEntity.ok(savedUser);
    }

    @GetMapping("/student/{userId}")
    public ResponseEntity<?> getStudentDetails(@PathVariable Long userId) {
        Optional<StudentProfile> profileOpt = studentProfileRepository.findByUserId(userId);
        if (profileOpt.isEmpty()) return ResponseEntity.notFound().build();
        
        StudentProfile profile = profileOpt.get();
        List<Attendance> attendances = attendanceRepository.findByStudentProfileId(profile.getId());
        List<Result> results = resultRepository.findByStudentProfileId(profile.getId());
        
        // Only return courses the student actually has records for
        List<Course> courses = attendances.stream()
            .map(Attendance::getCourse)
            .distinct()
            .toList();
        
        Map<String, Object> response = new HashMap<>();
        response.put("profile", profile);
        response.put("attendances", attendances);
        response.put("results", results);
        response.put("courses", courses);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/students")
    public ResponseEntity<?> getAllStudents() {
        return ResponseEntity.ok(studentProfileRepository.findAll());
    }

    @PostMapping("/admin/students")
    public ResponseEntity<?> addStudent(@RequestBody NewStudentRequest req) {
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username already exists"));
        }
        User newUser = new User();
        newUser.setUsername(req.getUsername());
        newUser.setPassword(req.getPassword());
        newUser.setRole("STUDENT");
        User savedUser = userRepository.save(newUser);
        
        StudentProfile profile = new StudentProfile();
        profile.setUser(savedUser);
        profile.setFullName(req.getFullName() != null && !req.getFullName().isEmpty() ? req.getFullName() : req.getUsername());
        profile.setRollNumber(req.getRollNumber());
        profile.setBranch(req.getBranch());
        profile.setCurrentYear(req.getCurrentYear());
        profile.setEmail(req.getEmail());
        studentProfileRepository.save(profile);
        
        return ResponseEntity.ok(profile);
    }

    @DeleteMapping("/admin/students/{profileId}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long profileId) {
        Optional<StudentProfile> profileOpt = studentProfileRepository.findById(profileId);
        if (profileOpt.isEmpty()) return ResponseEntity.notFound().build();
        StudentProfile profile = profileOpt.get();
        
        List<Attendance> attendances = attendanceRepository.findByStudentProfileId(profileId);
        attendanceRepository.deleteAll(attendances);
        List<Result> results = resultRepository.findByStudentProfileId(profileId);
        resultRepository.deleteAll(results);
        
        studentProfileRepository.delete(profile);
        userRepository.delete(profile.getUser());
        
        return ResponseEntity.ok(Map.of("message", "Student deleted successfully"));
    }

    @GetMapping("/admin/courses")
    public ResponseEntity<?> getAllCourses() {
        return ResponseEntity.ok(courseRepository.findAll());
    }

    @PostMapping("/admin/students/{profileId}/attendance")
    public ResponseEntity<?> addAttendance(@PathVariable Long profileId, @RequestBody Map<String, String> req) {
        Optional<StudentProfile> profileOpt = studentProfileRepository.findById(profileId);
        if (profileOpt.isEmpty()) return ResponseEntity.notFound().build();
        
        Optional<Course> courseOpt = courseRepository.findById(Long.parseLong(req.get("courseId")));
        if (courseOpt.isEmpty()) return ResponseEntity.badRequest().body(Map.of("message", "Course not found"));
        
        Attendance att = new Attendance();
        att.setStudentProfile(profileOpt.get());
        att.setCourse(courseOpt.get());
        att.setDate(LocalDate.parse(req.get("date")));
        att.setStatus(req.get("status"));
        
        attendanceRepository.save(att);
        
        return ResponseEntity.ok(Map.of("message", "Attendance added successfully"));
    }
}
