package com.stt.entity;
import jakarta.persistence.*;
@Entity
public class AppUser {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(unique=true,nullable=false) public String username;
  @Column(nullable=false) public String passwordHash; // never the plain password
}
