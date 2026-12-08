package com.jagannath.studentmanagementsystem.fees;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeePaymentRepository extends JpaRepository<FeePayment,Long> {


    List<FeePayment> findByFee_Student_Id(Long studentId);

    List<FeePayment> findByFee_Id(Long feeId);

    List<FeePayment> findByFee_Student_User_Username(String username);
}
