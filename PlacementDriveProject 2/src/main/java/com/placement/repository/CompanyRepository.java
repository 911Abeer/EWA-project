package com.placement.repository;

import com.placement.model.Company;
import java.util.List;

public interface CompanyRepository {
    void save(Company company) throws Exception;
    List<Company> findAll() throws Exception;
}
