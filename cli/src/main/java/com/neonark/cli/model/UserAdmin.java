/* UserAdmin.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Client-side rep of a user row from GET /api/admin/users. Matches the backends UserAdminResponse DTO. Roles
flattened to a List<String> so the CLI can display the access summary in one column. Phone and username may be null
since the DB columns are nullable. */

package com.neonark.cli.model;

import java.util.List;

public class UserAdmin {

    private Long id; // server-assigned PK
    private String fullName; // matches users.full_name
    private String email; // matches users.email, natural identifier
    private String phone; // matches users.phone, may be null
    private String username; // matches users.username, may be null
    private List<String> roles; // role names from user_roles join, e.g. ["ADMIN","STAFF"]

    // required for Jackson
    public UserAdmin() {
    }

    // getters
    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getUsername() { return username; }
    public List<String> getRoles() { return roles; }

    // setters for Jackson
    public void setId(Long id) { this.id = id; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setUsername(String username) { this.username = username; }
    public void setRoles(List<String> roles) { this.roles = roles; }
}