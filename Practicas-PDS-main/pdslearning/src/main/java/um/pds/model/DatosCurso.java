package um.pds.model;

public class DatosCurso {
    private String titulo;
    private String descripcion;
    private String categoria;
    private String dificultad;

    public DatosCurso(String titulo, String descripcion, String categoria, String dificultad) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.dificultad = dificultad;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDificultad() {
        return dificultad;
    }
} 