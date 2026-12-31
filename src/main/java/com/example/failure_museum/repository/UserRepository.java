package com.example.failure_museum.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.failure_museum.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

}
