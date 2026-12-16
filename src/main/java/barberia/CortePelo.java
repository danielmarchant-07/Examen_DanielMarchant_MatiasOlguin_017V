package barberia;

import java.time.LocalDate;
import java.time.LocalTime;

public class CortePelo extends Servicio {
    private String estilo;
    private boolean diseno;

    public CortePelo(String codigo, LocalDate fecha, LocalTime hora, int duracion, String estado, Cliente cliente, String estilo, boolean diseno) {
        super(codigo, fecha, hora, duracion, estado, cliente);
        this.estilo = estilo;
        this.diseno = diseno;
    }

    public double calcularPrecio() {
        double precio = 0;
        if (estilo.equals("Degradado")) precio = 10000;
        if (estilo.equals("Clásico")) precio = 8000;
        if (estilo.equals("Rapado")) precio = 6000;
        if (diseno) precio = precio + 2000;
        return precio;
    }

    public String getTipo() { return "Corte de pelo"; }
    public String getEstilo() { return estilo; }
    public boolean llevaDiseno() { return diseno; }
}
