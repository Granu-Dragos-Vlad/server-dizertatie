package com.example.springserver.repository.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "appointment_id")
    private Long id;

    @Column(name="docname")
    private String docname;

    @JsonProperty("appointment_date")
    @Column(name = "appointment_date")
    private LocalDateTime appointmentDate;

    @ManyToOne
    @JoinColumn(name="user_id",referencedColumnName = "user_id")
    @JsonIgnore
    private User user;

    @ManyToOne
    @JoinColumn(name="clinic_id", referencedColumnName = "clinic_id")
    @JsonIgnore
    private Clinic clinic;

    public Appointment() {}

    public Appointment(User user, Clinic clinic, LocalDateTime appointmentDate) {
        this.user = user;
        this.clinic = clinic;
        this.appointmentDate = appointmentDate;
    }
    public Appointment(User user, Clinic clinic, LocalDateTime appointmentDate, String docname) {
        this.user = user;
        this.clinic = clinic;
        this.appointmentDate = appointmentDate;
        this.docname=docname;
    }


   public String getDocname()
   {
       return this.docname;
   }

    public void setDocname(String docname) {
        this.docname = docname;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDateTime appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public Long getUser_id() {
        return user.getId();
    }

    public Long getClinic_id() {
        return clinic.getId();
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Clinic getClinic() {
        return clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id=" + id +
                ", appointmentDate=" + appointmentDate +
                ", user=" + user +
                ", clinic=" + clinic +
                ", docName='" + docname + '\'' +
                '}';
    }

}
