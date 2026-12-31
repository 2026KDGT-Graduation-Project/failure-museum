package com.example.failure_museum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.failure_museum.entity.RejectionLog;

@Repository
public interface RejectionLogRepository extends JpaRepository<RejectionLog, Long> {

}
