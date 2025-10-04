package com.repo;

import com.entity.Application;
import com.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findAllByApplicantId(Long applicantId);

    List<Application> findAllByStatusIn(List<ApplicationStatus> statuses);
}