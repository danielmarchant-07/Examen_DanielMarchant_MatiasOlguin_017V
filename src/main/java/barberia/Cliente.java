package barberia;

public class Cliente {
    private String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) {
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
}
