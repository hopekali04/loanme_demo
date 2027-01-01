package com.fintech.loanportal.repository;

import com.fintech.loanportal.entity.LoanProduct;
import com.fintech.loanportal.entity.LoanType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanProductRepository extends JpaRepository<LoanProduct, LoanType> {

    List<LoanProduct> findAllByOrderBySortOrder();
}
