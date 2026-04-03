package com.sms.backend.dto;

import lombok.Data;

@Data
public class NewStudentRequest {
    private String username;
    private String password;
    private String fullName;
    private String rollNumber;
    private String branch;
    private String currentYear;
    private String email;
}
