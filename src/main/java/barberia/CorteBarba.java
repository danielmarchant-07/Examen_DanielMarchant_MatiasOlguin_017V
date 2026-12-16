package barberia;

import java.time.LocalDate;
import java.time.LocalTime;

public class CorteBarba extends Servicio {
    private String tipoBarba;
    private boolean toallaAceite;

    public CorteBarba(String codigo, LocalDate fecha, LocalTime hora, int duracion, String estado, Cliente cliente, String tipoBarba, boolean toallaAceite) {
        super(codigo, fecha, hora, duracion, estado, cliente);
        this.tipoBarba = tipoBarba;
        this.toallaAceite = toallaAceite;
    }

    public double calcularPrecio() {
        double precio = 0;
        if (tipoBarba.equals("Perfilado")) precio = 10000;
        if (tipoBarba.equals("Afeitado")) precio = 3000;
        if (toallaAceite) precio = precio + 1500;
        return precio;
    }

    public String getTipo() { return "Corte de barba"; }
    public String getTipoBarba() { return tipoBarba; }
    public boolean incluyeToallaAceite() { return toallaAceite; }
}
