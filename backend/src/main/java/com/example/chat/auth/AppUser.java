package com.example.chat.auth;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="users")
public class AppUser {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(nullable=false, unique=true, length=40) public String username;
  @Column(nullable=false, unique=true, length=120) public String email;
  @Column(name="password_hash", nullable=false) public String passwordHash;
  @Column(name="display_name", nullable=false, length=60) public String displayName;
  @Column(name="avatar_url") public String avatarUrl;
  @Column(nullable=false, length=20) public String role="USER";
  @Column(nullable=false, length=20) public String status="ACTIVE";
  @Column(name="created_at", nullable=false) public Instant createdAt=Instant.now();
}
