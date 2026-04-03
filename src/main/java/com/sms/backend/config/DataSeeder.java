package com.sms.backend.config;

import com.sms.backend.entity.*;
import com.sms.backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.Arrays;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner initData(UserRepository userRepo, 
                                      StudentProfileRepository profileRepo,
                                      CourseRepository courseRepo,
                                      AttendanceRepository attendanceRepo,
                                      ResultRepository resultRepo) {
        return args -> {
            if (userRepo.findByUsername("pinky").isEmpty()) {
                User adminUser = new User();
                adminUser.setUsername("pinky");
                adminUser.setPassword("123456");
                adminUser.setRole("ADMIN");
                userRepo.save(adminUser);
            }

            if (userRepo.findByUsername("student1").isEmpty()) {
                User studentUser = new User();
                studentUser.setUsername("student1");
                studentUser.setPassword("password");
                studentUser.setRole("STUDENT");
                userRepo.save(studentUser);

                StudentProfile profile = new StudentProfile();
                profile.setUser(studentUser);
                profile.setFullName("John Doe");
                profile.setRollNumber("BTech12345");
                profile.setBranch("Computer Science");
                profile.setCurrentYear("3rd Year");
                profile.setEmail("john.doe@university.edu");
                profileRepo.save(profile);

                Course c1 = new Course();
                c1.setCourseName("Data Structures");
                c1.setCourseCode("CS201");
                c1.setScheduleTime("Mon/Wed 10:00 AM");
                
                Course c2 = new Course();
                c2.setCourseName("Algorithms");
                c2.setCourseCode("CS202");
                c2.setScheduleTime("Tue/Thu 11:30 AM");
                
                Course c3 = new Course();
                c3.setCourseName("Database Systems");
                c3.setCourseCode("CS301");
                c3.setScheduleTime("Fri 09:00 AM");
                
                courseRepo.saveAll(Arrays.asList(c1, c2, c3));

                Attendance a1 = new Attendance();
                a1.setStudentProfile(profile);
                a1.setCourse(c1);
                a1.setDate(LocalDate.now().minusDays(1));
                a1.setStatus("PRESENT");
                
                Attendance a2 = new Attendance();
                a2.setStudentProfile(profile);
                a2.setCourse(c2);
                a2.setDate(LocalDate.now().minusDays(2));
                a2.setStatus("ABSENT");
                
                attendanceRepo.saveAll(Arrays.asList(a1, a2));

                Result r1 = new Result();
                r1.setStudentProfile(profile);
                r1.setCourse(c1);
                r1.setGrade("A");
                r1.setBacklog(false);
                
                Result r2 = new Result();
                r2.setStudentProfile(profile);
                r2.setCourse(c2);
                r2.setGrade("F");
                r2.setBacklog(true);
                
                resultRepo.saveAll(Arrays.asList(r1, r2));
            }
        };
    }
}
