package com.example.springserver.repository.entity;

import java.time.LocalDateTime;

public class AppointmentDTO {
    private Long userId;
    private Long clinicId;
    private LocalDateTime appointmentDate;
    private String docname;

    public String getDocname()
    {
        return docname;
    }
    public void setDocname(String d)
    {

        this.docname=d;
    }


    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getClinicId() {
        return clinicId;
    }

    public void setClinicId(Long clinicId) {
        this.clinicId = clinicId;
    }

    public LocalDateTime getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDateTime appointmentDate) {
        this.appointmentDate = appointmentDate;
    }
}

