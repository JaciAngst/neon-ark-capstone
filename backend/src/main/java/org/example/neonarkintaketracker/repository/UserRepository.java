/* UserRepository.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Spring Data JPA repository for the User entity. Extends JpaRepository<User, Long> to inherit save/findById/findAll/
deleteById and the rest of the standard CRUD surface, plus paging and sorting variants. JpaRepository provides everything
the admin route requires. */

package org.example.neonarkintaketracker.repository;

import org.example.neonarkintaketracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}