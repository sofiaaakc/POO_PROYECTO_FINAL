/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package paq.proyecto;

/**
 *
 * @author aleja
 */
public class GestionReservas {

    private Reserva[] Reservas;
    private int conta;
    private ComprobantePago[] comprobantes;
    private int contaCompro;

    public GestionReservas() {
        this.Reservas = new Reserva[100];
        this.conta = 0;
        this.comprobantes = new ComprobantePago[100];
        this.contaCompro = 0;
    }

    private int parsearHora(String horaTexto) {
        if (horaTexto == null || !horaTexto.contains(":")) {
            return -1;
        }
        String parteHora = horaTexto.trim().split(":")[0].trim();
        if (!esEnteroPositivo(parteHora)) {
            return -1;
        }
        return Integer.parseInt(parteHora);
    }

    public boolean Validardispo(Cancha c, String fecha, String horainicio, int duracion) {
        

        if (c == null || "En Mantenimiento".equalsIgnoreCase(c.getEstado())) {
            return false;
        }
        if (duracion < 1 || duracion > 3 || fecha == null) {
            return false;
        }

        int inicioNuevo = parsearHora(horainicio);
        if (inicioNuevo < 8 || inicioNuevo > 23) {
            return false;
        }
        int finNuevo = inicioNuevo + duracion;
        if (finNuevo > 24) {
            return false;
        }

        for (int i = 0; i < conta; i++) {
            Reserva r = Reservas[i];
            if (r != null && r.getCcancha() != null
                    && r.getCcancha().getCodigo() == c.getCodigo()
                    && fecha.equals(r.getFecha())
                    && !"Cancelada".equalsIgnoreCase(r.getEstado())) {

                int inicioExistente = parsearHora(r.getHoraInicio());
                int finExistente = inicioExistente + r.getDuracion();

                boolean hayCruce = (inicioNuevo < finExistente) && (finNuevo > inicioExistente);
                if (hayCruce) {
                    return false;
                }
            }
        }
        return true;
    }

    public Reserva crearreserva(Jugador titular, Cancha c, Recepcionista recep,
            String fecha, String horaInicio, int duracion) {
        if (conta >= Reservas.length) {
            return null;
        }
        if (!Validardispo(c, fecha, horaInicio, duracion)) {
            return null;
        }

        Reserva nueva = new Reserva(titular, c, recep, fecha, horaInicio, duracion);
        Reservas[conta] = nueva;
        conta++;
        return nueva;
    }

    public boolean confirmaradelanto(int numCorr, double montoAdelanto) {
        for (int i = 0; i < conta; i++) {
            if (Reservas[i] != null && Reservas[i].getNumCorr() == numCorr
                    && "Pendiente".equals(Reservas[i].getEstado())) {
                return Reservas[i].confirmarReserva(montoAdelanto);
            }
        }
        return false;
    }

    public boolean inicarpartido(int numCorr, EncargadoCancha encargado) {
        for (int i = 0; i < conta; i++) {
            if (Reservas[i] != null && Reservas[i].getNumCorr() == numCorr
                    && "Confirmada".equals(Reservas[i].getEstado())) {
                Reservas[i].iniciarPartido(encargado);
                return true;
            }
        }
        return false;
    }

    public boolean registrarIncidencia(int numCorr, Incidencia inc) {
        if (inc == null) {
            return false;
        }
        for (int i = 0; i < conta; i++) {
            Reserva r = Reservas[i];
            if (r != null && r.getNumCorr() == numCorr
                    && !"Cancelada".equalsIgnoreCase(r.getEstado())
                    && !"Finalizada".equalsIgnoreCase(r.getEstado())) {
                return r.agregarIncidencia(inc);
            }
        }
        return false;
    }

    public ComprobantePago finalizaryemitircompro(int numCorr, String tipocompro, String ruc, String razonsocial) {
        if (tipocompro == null) {
            return null;
        }
        boolean esFactura = "Factura".equalsIgnoreCase(tipocompro.trim());
        if (esFactura && (ruc == null || ruc.trim().isEmpty()
                || razonsocial == null || razonsocial.trim().isEmpty())) {
            return null;
        }

        for (int i = 0; i < conta; i++) {
            Reserva r = Reservas[i];
            if (r != null && r.getNumCorr() == numCorr && "En Juego".equals(r.getEstado())) {
                if (contaCompro < comprobantes.length) {
                    r.cerrarPartido();
                    ComprobantePago comp = new ComprobantePago(tipocompro, r, ruc, razonsocial);
                    comp.generarcalculoauto();
                    comprobantes[contaCompro] = comp;
                    contaCompro++;
                    return comp;
                }
            }
        }
        return null;
    }

    public double cancelarreserva(int numCorr, int horasAnticipacion) {
        for (int i = 0; i < conta; i++) {
            if (Reservas[i] != null && Reservas[i].getNumCorr() == numCorr) {
                if (!"Finalizada".equals(Reservas[i].getEstado())
                        && !"Cancelada".equals(Reservas[i].getEstado())) {
                    return Reservas[i].cancelarreserva(horasAnticipacion);
                }
            }
        }
        return -1;
    }

    public String reporteocupacio() {
        String texto = "=== REPORTE DE OCUPACIÓN ===\n";
        int totalHoras = 0;
        for (int i = 0; i < conta; i++) {
            Reserva r = Reservas[i];
            if (r != null && !"Cancelada".equalsIgnoreCase(r.getEstado())) {
                int codCancha = (r.getCcancha() != null) ? r.getCcancha().getCodigo() : 0;
                totalHoras += r.getDuracion();
                texto += "Cancha: " + codCancha
                        + " | Fecha: " + r.getFecha()
                        + " | Hora: " + r.getHoraInicio()
                        + " | Duración: " + r.getDuracion() + "h"
                        + " | Estado: " + r.getEstado() + "\n";
            }
        }
        texto += "Total horas ocupadas: " + totalHoras + "\n";
        return texto;
    }

    public String reporteproductividad() {
        String texto = "=== REPORTE DE PRODUCTIVIDAD ===\n";
        for (int i = 0; i < conta; i++) {
            Reserva r = Reservas[i];
            if (r != null) {
                String nombreRecep = (r.getRecepcionRegistro() != null)
                        ? r.getRecepcionRegistro().getNom()
                        : "Sin asignar";
                String nombreEncargado = (r.getEncargadoSupervision() != null)
                        ? r.getEncargadoSupervision().getNom()
                        : "Sin asignar";
                texto += "Reserva #" + r.getNumCorr()
                        + " | Recepcionista: " + nombreRecep
                        + " | Encargado: " + nombreEncargado + "\n";
            }
        }
        return texto;
    }

    public String reportetopjuga() {
        Jugador[] unicos = new Jugador[conta];
        int cantUnicos = 0;

        for (int i = 0; i < conta; i++) {
            Jugador actual = (Reservas[i] != null) ? Reservas[i].getJugadorTitular() : null;
            if (actual != null && actual.getReserF() > 0) {
                boolean yaExiste = false;
                for (int j = 0; j < cantUnicos; j++) {
                    if (unicos[j].getDni() == actual.getDni()) {
                        yaExiste = true;
                        break;
                    }
                }
                if (!yaExiste) {
                    unicos[cantUnicos++] = actual;
                }
            }
        }

        for (int i = 0; i < cantUnicos - 1; i++) {
            for (int j = 0; j < cantUnicos - 1 - i; j++) {
                if (unicos[j].getReserF() < unicos[j + 1].getReserF()) {
                    Jugador temp = unicos[j];
                    unicos[j] = unicos[j + 1];
                    unicos[j + 1] = temp;
                }
            }
        }

        String texto = "=== TOP JUGADORES ===\n";
        for (int i = 0; i < cantUnicos; i++) {
            texto += (i + 1) + ". " + unicos[i].getNom() + " " + unicos[i].getApell()
                    + " - Reservas finalizadas: " + unicos[i].getReserF() + "\n";
        }
        return texto;
    }

    private boolean esEnteroPositivo(String texto) {
        if (texto == null) {
            return false;
        }
        String t = texto.trim();
        if (t.isEmpty()) {
            return false;
        }
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }


    public String motivoRechazoReserva(Cancha c, String fecha, String horainicio, int duracion) {
        if (c == null) {
            return "Debe seleccionar una cancha válida.";
        }
        if ("En Mantenimiento".equalsIgnoreCase(c.getEstado())) {
            return "La cancha " + c.getNombre() + " está En Mantenimiento y no puede reservarse.";
        }
        if ("Ocupada".equalsIgnoreCase(c.getEstado())) {
            return "La cancha " + c.getNombre() + " se encuentra Ocupada en este momento.";
        }
        if (fecha == null || fecha.trim().isEmpty()) {
            return "Debe indicar una fecha para la reserva.";
        }
        if (duracion < 1 || duracion > 3) {
            return "La duración de la reserva debe ser de 1 a 3 horas.";
        }

        int inicioNuevo = parsearHora(horainicio);
        if (inicioNuevo < 0) {
            return "Formato de hora inválido. Use HH:mm (ejemplo: 18:00).";
        }
        if (inicioNuevo < 8 || inicioNuevo > 23 || (inicioNuevo + duracion) > 24) {
            return "El horario de atención es de 08:00 a 23:00 (sin exceder las 24:00).";
        }

        int finNuevo = inicioNuevo + duracion;
        for (int i = 0; i < conta; i++) {
            Reserva r = Reservas[i];
            if (r != null && r.getCcancha() != null
                    && r.getCcancha().getCodigo() == c.getCodigo()
                    && fecha.equals(r.getFecha())
                    && !"Cancelada".equalsIgnoreCase(r.getEstado())) {

                int inicioExistente = parsearHora(r.getHoraInicio());
                int finExistente = inicioExistente + r.getDuracion();

                if ((inicioNuevo < finExistente) && (finNuevo > inicioExistente)) {
                    return "La cancha " + c.getNombre() + " ya está reservada de "
                            + inicioExistente + ":00 a " + finExistente + ":00.";
                }
            }
        }
        return "";
    }
    
    public String reporteingresos() {
        double totalCanchas = 0.0;
        double totalServicios = 0.0;
        double totalPaquetes = 0.0;
        double totalGeneral = 0.0;

        for (int i = 0; i < contaCompro; i++) {
            ComprobantePago c = comprobantes[i];
            if (c != null && c.getReserva() != null) {
                Reserva r = c.getReserva();
                totalCanchas += r.calcularcostoalquiler();
                totalServicios += r.calcularMontoServicios();
                totalPaquetes += r.calcularMontoPaquetes();
                totalGeneral += c.getTotal();
            }
        }

        return "=== REPORTE DE INGRESOS ===\n"
                + "Comprobantes emitidos: " + contaCompro + "\n"
                + "Ingresos por canchas: S/ " + totalCanchas + "\n"
                + "Ingresos por servicios adicionales: S/ " + totalServicios + "\n"
                + "Ingresos por paquetes promocionales: S/ " + totalPaquetes + "\n"
                + "Total recaudado (con IGV): S/ " + totalGeneral + "\n";
    }

    public Reserva[] getReservas() {
        return Reservas;
    }

    public int getConta() {
        return conta;
    }

    public ComprobantePago[] getComprobantes() {
        return comprobantes;
    }

    public int getContaCompro() {
        return contaCompro;
    }
}
