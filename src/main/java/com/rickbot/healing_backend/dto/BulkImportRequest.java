package com.rickbot.healing_backend.dto;

import java.util.List;

public class BulkImportRequest {
    private List<AdminDoctorRequest> doctors;
    // if set, overrides each doctor's own password
    private String passwordForAll;

    public BulkImportRequest() {}

    public List<AdminDoctorRequest> getDoctors() { return doctors; }
    public void setDoctors(List<AdminDoctorRequest> doctors) { this.doctors = doctors; }
    public String getPasswordForAll() { return passwordForAll; }
    public void setPasswordForAll(String passwordForAll) { this.passwordForAll = passwordForAll; }
}
