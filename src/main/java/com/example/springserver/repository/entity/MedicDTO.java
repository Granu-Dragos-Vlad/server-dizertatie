package com.example.springserver.repository.entity;

public class MedicDTO {

    private Long id;
    private String nume;
    private String email;
    private String specializare;
    private String codParafa;

    public MedicDTO() {}

    public MedicDTO(Long id, String nume, String email, String specializare, String codParafa) {
        this.id = id;
        this.nume = nume;
        this.email = email;
        this.specializare = specializare;
        this.codParafa = codParafa;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSpecializare() {
        return specializare;
    }

    public void setSpecializare(String specializare) {
        this.specializare = specializare;
    }

    public String getCodParafa() {
        return codParafa;
    }

    public void setCodParafa(String codParafa) {
        this.codParafa = codParafa;
    }
}

