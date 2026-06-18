package um.pds.model;

import java.time.LocalDate;

public class DatosPerfil {
    private String nombreReal;
    private String email;
    private String password;
    private LocalDate fechaNacimiento;
    private boolean premium;

    public DatosPerfil(String nombreReal, String email, String password, LocalDate fechaNacimiento, boolean premium) {
        this.nombreReal = nombreReal;
        this.email = email;
        this.password = password;
        this.fechaNacimiento = fechaNacimiento;
        this.premium = premium;
    }

    public String getNombreReal() {
        return nombreReal;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public boolean isPremium() {
        return premium;
    }
} 