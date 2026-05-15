/* RoleRepository.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Spring Data JPA repository for the Role entity. Extends JpaRepository<Role, Long> to inherit save/findById/findAll/
deleteById and the rest of the standard CRUD surface, plus paging and sorting variants. JpaRepository provides everything
the admin route requires. */

package org.example.neonarkintaketracker.repository;

import org.example.neonarkintaketracker.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
}