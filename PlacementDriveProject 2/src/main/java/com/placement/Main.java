package com.placement;

import com.placement.config.AppConfig;
import com.placement.model.*;
import com.placement.repository.*;
import com.placement.service.PlacementService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        try(AnnotationConfigApplicationContext context=new AnnotationConfigApplicationContext(AppConfig.class);
            Scanner sc=new Scanner(System.in)){
            StudentRepository students=context.getBean(StudentRepository.class);
            CompanyRepository companies=context.getBean(CompanyRepository.class);
            PlacementService placement=context.getBean(PlacementService.class);
            seedDemoData(students,companies);
            boolean running=true;
            while(running){
                System.out.println("\n===== UNIVERSITY PLACEMENT DRIVE SYSTEM =====");
                System.out.println("1. Add student\n2. Add company\n3. View students and companies\n4. Run concurrent shortlisting\n5. Company-wise shortlist report\n6. Student-wise eligible companies\n0. Exit");
                System.out.print("Enter choice: ");
                String choice=sc.nextLine().trim();
                try{
                    switch(choice){
                        case "1" -> addStudent(sc,students);
                        case "2" -> addCompany(sc,companies);
                        case "3" -> showData(students,companies);
                        case "4" -> placement.runShortlisting();
                        case "5" -> {System.out.print("Enter company ID: ");placement.showCompanyReport(Integer.parseInt(sc.nextLine().trim()));}
                        case "6" -> {System.out.print("Enter student ID: ");placement.showStudentCompanies(Integer.parseInt(sc.nextLine().trim()));}
                        case "0" -> running=false;
                        default -> System.out.println("Invalid choice. Try again.");
                    }
                }catch(Exception e){System.out.println("Operation failed: "+e.getMessage());}
            }
            System.out.println("Thank you for using the Placement Drive System.");
        }catch(Exception e){System.out.println("Could not start application. Check MySQL setup and application.properties. Details: "+e.getMessage());}
    }

    private static void seedDemoData(StudentRepository sr,CompanyRepository cr)throws Exception{
        if(!sr.findAll().isEmpty()||!cr.findAll().isEmpty())return;
        sr.save(new Student(101,"Aarav Sharma",8.7,Set.of("Java","SQL","HTML","CSS")));
        sr.save(new Student(102,"Diya Verma",9.1,Set.of("Java","Python","SQL","Spring")));
        sr.save(new Student(103,"Kabir Singh",7.4,Set.of("HTML","CSS","JavaScript")));
        sr.save(new Student(104,"Meera Gupta",8.2,Set.of("Java","SQL","Spring","Python")));
        sr.save(new Student(105,"Rohan Das",6.9,Set.of("C++","HTML","CSS")));
        cr.save(new Company(1,"TechNova",7.5,Set.of("Java","SQL")));
        cr.save(new Company(2,"WebWorks",7.0,Set.of("HTML","CSS")));
        cr.save(new Company(3,"DataSphere",8.0,Set.of("Python","SQL")));
        System.out.println("Sample students and companies added for the first run.");
    }
    private static void addStudent(Scanner sc,StudentRepository repo)throws Exception{
        System.out.print("Student ID: ");int id=Integer.parseInt(sc.nextLine().trim());
        System.out.print("Student name: ");String name=sc.nextLine().trim();
        System.out.print("CGPA (0-10): ");double cgpa=Double.parseDouble(sc.nextLine().trim());
        if(cgpa<0||cgpa>10)throw new IllegalArgumentException("CGPA must be between 0 and 10.");
        System.out.print("Skills (comma separated): ");Set<String> skills=parseSkills(sc.nextLine());
        repo.save(new Student(id,name,cgpa,skills));System.out.println("Student saved.");
    }
    private static void addCompany(Scanner sc,CompanyRepository repo)throws Exception{
        System.out.print("Company ID: ");int id=Integer.parseInt(sc.nextLine().trim());
        System.out.print("Company name: ");String name=sc.nextLine().trim();
        System.out.print("Minimum CGPA (0-10): ");double cgpa=Double.parseDouble(sc.nextLine().trim());
        if(cgpa<0||cgpa>10)throw new IllegalArgumentException("Minimum CGPA must be between 0 and 10.");
        System.out.print("Required skills (comma separated): ");Set<String> skills=parseSkills(sc.nextLine());
        repo.save(new Company(id,name,cgpa,skills));System.out.println("Company saved.");
    }
    private static Set<String> parseSkills(String input){Set<String> out=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);for(String s:input.split(","))if(!s.trim().isEmpty())out.add(s.trim());return out;}
    private static void showData(StudentRepository sr,CompanyRepository cr)throws Exception{
        System.out.println("\nSTUDENTS");for(Student s:sr.findAll())System.out.println(s.getId()+" | "+s.getName()+" | CGPA "+s.getCgpa()+" | "+s.getSkills());
        System.out.println("\nCOMPANIES");for(Company c:cr.findAll())System.out.println(c.getId()+" | "+c.getName()+" | Minimum CGPA "+c.getMinimumCgpa()+" | "+c.getRequiredSkills());
    }
}
