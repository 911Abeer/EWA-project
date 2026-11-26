package com.placement.service;

import com.placement.model.*;
import com.placement.repository.*;
import com.placement.util.StudentComparators;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class PlacementService {
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final ShortlistRepository shortlistRepository;
    private final NotificationService notificationService;

    public PlacementService(StudentRepository studentRepository, CompanyRepository companyRepository,
                            ShortlistRepository shortlistRepository,
                            @Qualifier("consoleNotification") NotificationService notificationService) {
        this.studentRepository=studentRepository;
        this.companyRepository=companyRepository;
        this.shortlistRepository=shortlistRepository;
        this.notificationService=notificationService;
    }

    public void runShortlisting() throws Exception {
        // One read-only snapshot is shared by all company worker threads.
        List<Student> students=List.copyOf(studentRepository.findAll());
        List<Company> companies=companyRepository.findAll();
        if(students.isEmpty()||companies.isEmpty()){
            System.out.println("Add at least one student and one company first."); return;
        }
        ExecutorService pool=Executors.newFixedThreadPool(Math.min(3,companies.size()));
        Map<String,List<ShortlistResult>> resultsByCompany=new ConcurrentHashMap<>();
        List<Future<?>> tasks=new ArrayList<>();
        try {
            for(Company company:companies){
                tasks.add(pool.submit(()->{
                    try {
                        List<ShortlistResult> results=processCompany(company,students);
                        shortlistRepository.replaceCompanyResults(company.getId(),results);
                        resultsByCompany.put(company.getName(),results);
                        System.out.println("Worker " + Thread.currentThread().getName()+" processed "+company.getName());
                    } catch(Exception e){throw new RuntimeException(e);}
                }));
            }
            for(Future<?> task:tasks)task.get();
        } finally {pool.shutdown();}
        System.out.println("\nSHORTLISTING COMPLETED");
        for(Company company:companies)printCompanySummary(company,resultsByCompany.get(company.getName()));
    }

    private List<ShortlistResult> processCompany(Company company,List<Student> students){
        List<ShortlistResult> results=new ArrayList<>();
        for(Student student:students){
            Set<String> matched=student.getSkills().stream()
                    .filter(skill->company.getRequiredSkills().stream().anyMatch(req->req.equalsIgnoreCase(skill)))
                    .collect(Collectors.toCollection(()->new TreeSet<>(String.CASE_INSENSITIVE_ORDER)));
            boolean eligible=student.getCgpa()>=company.getMinimumCgpa() && matched.containsAll(company.getRequiredSkills());
            results.add(new ShortlistResult(student,company,eligible,matched));
        }
        results.sort(StudentComparators.BY_MATCHED_SKILLS);
        return results;
    }

    private void printCompanySummary(Company company,List<ShortlistResult> results){
        if(results==null)return;
        List<ShortlistResult> eligible=results.stream().filter(ShortlistResult::isEligible).sorted(StudentComparators.BY_MATCHED_SKILLS).toList();
        long rejected=results.size()-eligible.size();
        System.out.println("\nCompany: "+company.getName()+" | Applicants: "+results.size()+" | Eligible: "+eligible.size()+" | Rejected: "+rejected);
        System.out.println("Top candidates:");
        if(eligible.isEmpty())System.out.println("  No eligible students.");
        else eligible.stream().limit(3).forEach(r->System.out.printf("  %s | CGPA: %.2f | Matched skills: %s%n",r.getStudent().getName(),r.getStudent().getCgpa(),r.getMatchedSkills()));
        notificationService.send(company.getName(),eligible.size()+" students shortlisted.");
    }

    public void showCompanyReport(int companyId)throws Exception{
        List<ShortlistResult> results=shortlistRepository.findByCompany(companyId);
        if(results.isEmpty()){System.out.println("No results found. Run shortlisting first.");return;}
        results.sort((a,b)->StudentComparators.BY_CGPA.compare(a.getStudent(),b.getStudent()));
        System.out.println("\nCOMPANY-WISE REPORT");
        for(ShortlistResult r:results)System.out.printf("%-18s CGPA: %.2f | %-8s | Matched: %s%n",r.getStudent().getName(),r.getStudent().getCgpa(),r.isEligible()?"ELIGIBLE":"REJECTED",r.getMatchedSkills());
    }

    public void showStudentCompanies(int studentId)throws Exception{
        List<ShortlistResult> results=shortlistRepository.findEligibleCompaniesForStudent(studentId);
        if(results.isEmpty()){System.out.println("No eligible companies found. Run shortlisting first or check the student ID.");return;}
        System.out.println("\nELIGIBLE COMPANIES FOR STUDENT ID "+studentId);
        for(ShortlistResult r:results)System.out.println("- "+r.getCompany().getName()+" (matched skills: "+r.getMatchedSkills()+")");
    }
}
