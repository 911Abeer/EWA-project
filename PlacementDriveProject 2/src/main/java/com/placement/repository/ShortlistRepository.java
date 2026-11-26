package com.placement.repository;

import com.placement.model.ShortlistResult;
import java.util.List;

public interface ShortlistRepository {
    void replaceCompanyResults(int companyId, List<ShortlistResult> results) throws Exception;
    List<ShortlistResult> findByCompany(int companyId) throws Exception;
    List<ShortlistResult> findEligibleCompaniesForStudent(int studentId) throws Exception;
}
