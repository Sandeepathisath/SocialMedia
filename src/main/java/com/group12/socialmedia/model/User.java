package com.group12.socialmedia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name="users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true)
    private String email;

    @Column(name = "firstName",nullable = false)
    private String fname;

    @Column(name = "lastName",nullable = false)
    private String lname;

    @Column(nullable = false)
    private String passwordHash;

    private String bio;

    @Column(updatable = false)
    private Date joinDate;

    private int postCount;
    private int friendCount;

    @Column(nullable = true)
    private String profilePicPath;

    @Column(nullable = true)
    private String coverPicPath;

    public Long getId() {
        return id;
    }

    public int getFriendCount() {
        return friendCount;
    }

    public void setFriendCount(int friendCount) {
        this.friendCount = friendCount;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @PrePersist
    protected void onCreate() {
        if (this.joinDate == null) {
            this.joinDate = new Date();
        }
    }

}