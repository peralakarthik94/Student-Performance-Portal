package com.programmingAPI.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.programmingAPI.entity.Marks;
import com.programmingAPI.entity.Student;
import com.programmingAPI.entity.User;
import com.programmingAPI.repository.MarksRepository;
import com.programmingAPI.repository.StudentRepository;
import com.programmingAPI.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final MarksRepository marksRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.programmingAPI.repository.AdminRepository adminRepository;

    public DataInitializer(UserRepository userRepository,
                           StudentRepository studentRepository,
                           MarksRepository marksRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.marksRepository = marksRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // If there are no users in the database, insert default accounts
        if (userRepository.count() == 0) {
            System.out.println("🌱 Initializing default database users and records...");

            // 1. Create Admin user
            User admin = new User();
            admin.setName("Administrator");
            admin.setEmail("admin@gmail.com");
            admin.setPassword("admin123");
            admin.setRole("ADMIN");
            userRepository.save(admin);

            // Create Admin profile entity
            com.programmingAPI.entity.Admin adminProfile = new com.programmingAPI.entity.Admin();
            adminProfile.setUsername("admin@gmail.com");
            adminProfile.setPassword("admin123");
            adminProfile.setName("Administrator");
            adminProfile.setEmail("admin@gmail.com");
            adminProfile.setDesignation("System Administrator");
            adminProfile.setDepartment("Information Technology");
            adminProfile.setPhone("+1-555-0199");
            adminProfile.setAbout("Lead portal administrator supervising grade and academic tracking metrics.");
            adminRepository.save(adminProfile);

            // 2. Create Student user
            User studentUser = new User();
            studentUser.setName("Test Student");
            studentUser.setEmail("student@gmail.com");
            studentUser.setPassword("student123");
            studentUser.setRole("STUDENT");
            userRepository.save(studentUser);

            // 3. Create Student profile
            Student student = new Student();
            student.setName("Test Student");
            student.setEmail("student@gmail.com");
            student.setPassword("student123");
            student.setDepartment("Computer Science");
            student.setYear(3);
            studentRepository.save(student);

            // 4. Create default marks for the student
            Marks m1 = new Marks();
            m1.setSubject("Mathematics");
            m1.setMarks(88);
            m1.setMaxMarks(100);
            m1.setSemester(5);
            m1.setExamType("Semester");
            m1.setStudent(student);
            marksRepository.save(m1);

            Marks m2 = new Marks();
            m2.setSubject("Physics");
            m2.setMarks(82);
            m2.setMaxMarks(100);
            m2.setSemester(5);
            m2.setExamType("Semester");
            m2.setStudent(student);
            marksRepository.save(m2);

            Marks m3 = new Marks();
            m3.setSubject("Chemistry");
            m3.setMarks(90);
            m3.setMaxMarks(100);
            m3.setSemester(5);
            m3.setExamType("Semester");
            m3.setStudent(student);
            marksRepository.save(m3);

            System.out.println("✅ Database initialization complete!");
        }
    }
}
