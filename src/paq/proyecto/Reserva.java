/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package paq.proyecto;

/**
 *
 * @author aleja
 */
public class Reserva {

    private static int contador = 1;
    private int numCorr;
    private Jugador jugadorTitular;
    private Cancha ccancha;
    private Recepcionista recepcionRegistro;
    private EncargadoCancha encargadoSupervision;
    private String fecha;
    private String horaInicio;
    private int duracion;

    private Jugador[] jugadoresParticipantes;
    private int cantParticipantes;

    private Facturable[] items;
    private int cantItems;

    private Incidencia[] incidencias;
    private int cantIncidencias;

    private String estado;
    private String[] historialestados;
    private int cantEstados;

    private double adelantopagado;

    public Reserva(Jugador jugadorTitular, Cancha ccancha, Recepcionista recepcionRegistro,
            String fecha, String horaInicio, int duracion) {
        this.numCorr = contador++;
        this.jugadorTitular = jugadorTitular;
        this.ccancha = ccancha;
        this.recepcionRegistro = recepcionRegistro;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.duracion = duracion;

        this.jugadoresParticipantes = new Jugador[22];
        this.cantParticipantes = 0;

        this.items = new Facturable[15];
        this.cantItems = 0;

        this.incidencias = new Incidencia[10];
        this.cantIncidencias = 0;

        this.historialestados = new String[10];
        this.cantEstados = 0;

        this.adelantopagado = 0.0;
        registrarCambioEstado("Pendiente");
    }

    private void registrarCambioEstado(String nuevoEstado) {
        this.estado = nuevoEstado;
        if (cantEstados < historialestados.length) {
            historialestados[cantEstados] = nuevoEstado;
            cantEstados++;
        }
    }

    private boolean estaCerradaOCancelada() {
        return "Finalizada".equalsIgnoreCase(estado) || "Cancelada".equalsIgnoreCase(estado);
    }

    public boolean agregarParticipante(Jugador j) {
        if (estaCerradaOCancelada() || j == null || cantParticipantes >= jugadoresParticipantes.length) {
            return false;
        }
        if (ccancha != null && ccancha.getCapMaxJugadores() > 0
                && cantParticipantes >= ccancha.getCapMaxJugadores()) {
            return false;
        }
        jugadoresParticipantes[cantParticipantes] = j;
        cantParticipantes++;
        return true;
    }

    public boolean agregarItem(Facturable item) {
        if (estaCerradaOCancelada() || item == null || cantItems >= items.length) {
            return false;
        }

        if (item instanceof ServicioAdicional) {
            ServicioAdicional serv = (ServicioAdicional) item;
            if (serv.getStockDispo() <= 0) {
                return false;
            }
            serv.setStockDispo(serv.getStockDispo() - 1);
        } else if (item instanceof PaquetePromocional) {
            PaquetePromocional paq = (PaquetePromocional) item;
            ServicioAdicional[] incluidos = paq.getServiIncluidos();
            if (incluidos != null) {
                for (int i = 0; i < incluidos.length; i++) {
                    if (incluidos[i] != null && incluidos[i].getStockDispo() <= 0) {
                        return false;
                    }
                }
                for (int i = 0; i < incluidos.length; i++) {
                    if (incluidos[i] != null) {
                        incluidos[i].setStockDispo(incluidos[i].getStockDispo() - 1);
                    }
                }
            }
        }

        items[cantItems] = item;
        cantItems++;
        return true;
    }

    private void reponerStockItems() {
        for (int i = 0; i < cantItems; i++) {
            Facturable item = items[i];
            if (item instanceof ServicioAdicional) {
                ServicioAdicional serv = (ServicioAdicional) item;
                serv.setStockDispo(serv.getStockDispo() + 1);
            } else if (item instanceof PaquetePromocional) {
                PaquetePromocional paq = (PaquetePromocional) item;
                ServicioAdicional[] incluidos = paq.getServiIncluidos();
                if (incluidos != null) {
                    for (int j = 0; j < incluidos.length; j++) {
                        if (incluidos[j] != null) {
                            incluidos[j].setStockDispo(incluidos[j].getStockDispo() + 1);
                        }
                    }
                }
            }
        }
    }

    public boolean agregarIncidencia(Incidencia inc) {
        if (estaCerradaOCancelada() || inc == null || cantIncidencias >= incidencias.length) {
            return false;
        }
        incidencias[cantIncidencias] = inc;
        cantIncidencias++;
        return true;
    }

    public boolean confirmarReserva(double montoadelanto) {
        if (estaCerradaOCancelada() || !"Pendiente".equals(estado)) {
            return false;
        }
        double montoBase = calcularcostoalquiler() + calculartotalitems();
        double adelantoMinimo = montoBase * 0.5;
        if (montoadelanto < adelantoMinimo) {
            return false;
        }
        this.adelantopagado = montoadelanto;
        registrarCambioEstado("Confirmada");
        return true;
    }

    public void iniciarPartido(EncargadoCancha encargado) {
        if (!estaCerradaOCancelada() && "Confirmada".equals(estado)) {
            this.encargadoSupervision = encargado;
            if (ccancha != null) {
                ccancha.setEstado("Ocupada");
            }
            registrarCambioEstado("En Juego");
        }
    }

    public void cerrarPartido() {
        if (!estaCerradaOCancelada() && "En Juego".equals(estado)) {
            if (ccancha != null) {
                ccancha.setEstado("Disponible");
            }
            if (jugadorTitular != null) {
                jugadorTitular.aumentarreservasf();
            }
            registrarCambioEstado("Finalizada");
        }
    }

    public double cancelarreserva(int horasanticipacion) {
        if (estaCerradaOCancelada()) {
            return -1;
        }
        if ("En Juego".equals(estado) && ccancha != null) {
            ccancha.setEstado("Disponible");
        }
        reponerStockItems();
        registrarCambioEstado("Cancelada");

        if (horasanticipacion >= 24) {
            double devuelto = adelantopagado;
            adelantopagado = 0.0;
            return devuelto;
        } else {
            return 0.0;
        }
    }

    public double calcularcostoalquiler() {
        if (ccancha == null) {
            return 0.0;
        }
        double costoBruto = ccancha.calcularTarifaBaseXHr() * duracion;
        double descuento = (jugadorTitular != null) ? jugadorTitular.Calculardsct(duracion) : 0.0;
        return Math.max(0.0, costoBruto - descuento);
    }

    public double calculartotalitems() {
        double suma = 0.0;
        for (int i = 0; i < cantItems; i++) {
            if (items[i] != null) {
                suma += items[i].calcularMonto();
            }
        }
        return suma;
    }

    public double calculartotalincidencias() {
        double suma = 0.0;
        for (int i = 0; i < cantIncidencias; i++) {
            if (incidencias[i] != null) {
                suma += incidencias[i].getMontoCargo();
            }
        }
        return suma;
    }

    public double calcularMontoServicios() {
        double suma = 0.0;
        for (int i = 0; i < cantItems; i++) {
            if (items[i] != null && items[i] instanceof ServicioAdicional) {
                suma += items[i].calcularMonto();
            }
        }
        return suma;
    }

    public double calcularMontoPaquetes() {
        double suma = 0.0;
        for (int i = 0; i < cantItems; i++) {
            if (items[i] != null && items[i] instanceof PaquetePromocional) {
                suma += items[i].calcularMonto();
            }
        }
        return suma;
    }

    public Jugador getJugadorTitular() {
        return jugadorTitular;
    }

    public void setJugadorTitular(Jugador jugadorTitular) {
        if (!estaCerradaOCancelada()) {
            this.jugadorTitular = jugadorTitular;
        }
    }

    public Cancha getCcancha() {
        return ccancha;
    }

    public void setCcancha(Cancha ccancha) {
        if (!estaCerradaOCancelada()) {
            this.ccancha = ccancha;
        }
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        if (!estaCerradaOCancelada()) {
            this.fecha = fecha;
        }
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        if (!estaCerradaOCancelada()) {
            this.horaInicio = horaInicio;
        }
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        if (!estaCerradaOCancelada()) {
            this.duracion = duracion;
        }
    }

    public double getAdelantopagado() {
        return adelantopagado;
    }

    public void setAdelantopagado(double adelantopagado) {
        if (!estaCerradaOCancelada()) {
            this.adelantopagado = adelantopagado;
        }
    }

    public int getNumCorr() {
        return numCorr;
    }

    public Recepcionista getRecepcionRegistro() {
        return recepcionRegistro;
    }

    public EncargadoCancha getEncargadoSupervision() {
        return encargadoSupervision;
    }

    public String getEstado() {
        return estado;
    }

    public Jugador[] getJugadoresParticipantes() {
        return jugadoresParticipantes;
    }

    public int getCantParticipantes() {
        return cantParticipantes;
    }

    public Facturable[] getItems() {
        return items;
    }

    public int getCantItems() {
        return cantItems;
    }

    public Incidencia[] getIncidencias() {
        return incidencias;
    }

    public int getCantIncidencias() {
        return cantIncidencias;
    }

    public String[] getHistorialestados() {
        return historialestados;
    }

    public int getCantEstados() {
        return cantEstados;
    }
}
