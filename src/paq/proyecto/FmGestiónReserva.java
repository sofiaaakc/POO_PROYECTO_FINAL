/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package paq.proyecto;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
/**
 *
 * @author GONZALO
 */
public class FmGestiónReserva extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FmGestiónReserva.class.getName());
    private DefaultTableModel modelo;
    private GestionReservas GR;
    private GestionCancha GC;
    private GestionJugadores GJ;
    private GestionEmpleados GE;
    /**
     * Creates new form FmGestiónReserva
     */
    
    public FmGestiónReserva() {
        this(new GestionReservas(), new GestionCancha(), new GestionJugadores(), new GestionEmpleados());
    }
    
    public FmGestiónReserva(GestionReservas GR, GestionCancha GC, GestionJugadores GJ, GestionEmpleados GE) {
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        this.GR = (GR != null) ? GR : new GestionReservas();
        this.GC = (GC != null) ? GC : new GestionCancha();
        this.GJ = (GJ != null) ? GJ : new GestionJugadores();
        this.GE = (GE != null) ? GE : new GestionEmpleados();

        modelo = new DefaultTableModel();
        modelo.addColumn("N°");
        modelo.addColumn("Titular");
        modelo.addColumn("Cancha");
        modelo.addColumn("Recepcionista");
        modelo.addColumn("Hora Inicio");
        modelo.addColumn("Duración");
        modelo.addColumn("Estado");

        jTable1.setModel(modelo);
        cargarCombos();
        CargarTablas();
    }
    
    private void cargarCombos() {
        CBcancha.removeAllItems();
        Cancha[] canchas = GC.getArreglo();
        for (int i = 0; i < GC.getConta(); i++) {
            if (canchas[i] != null) {
                CBcancha.addItem(canchas[i].getCodigo() + " - " + canchas[i].getNombre() + " (" + canchas[i].getTipo() + ")");
            }
        }

        CBrecepcionista.removeAllItems();
        Empleado[] empleados = GE.getLista();
        for (int i = 0; i < GE.getConta(); i++) {
            if (empleados[i] != null && empleados[i] instanceof Recepcionista) {
                CBrecepcionista.addItem(empleados[i].getDni() + " - " + empleados[i].getNom());
            }
        }
    }
    
    private Cancha obtenerCanchaSeleccionada() {
        Object sel = CBcancha.getSelectedItem();
        if (sel == null) {
            return null;
        }
        String texto = sel.toString();
        String codTexto = texto.split(" - ")[0].trim();
        if (!esNumeroEntero(codTexto)) {
            return null;
        }
        int cod = Integer.parseInt(codTexto);
        Cancha[] canchas = GC.getArreglo();
        for (int i = 0; i < GC.getConta(); i++) {
            if (canchas[i] != null && canchas[i].getCodigo() == cod) {
                return canchas[i];
            }
        }
        return null;
    }

    private Recepcionista obtenerRecepcionistaSeleccionado() {
        Object sel = CBrecepcionista.getSelectedItem();
        if (sel == null) {
            return null;
        }
        String texto = sel.toString();
        int dni = Integer.parseInt(texto.split(" - ")[0].trim());
        int pos = GE.buscarPosPorDni(dni);
        if (pos != -1 && GE.getLista()[pos] instanceof Recepcionista) {
            return (Recepcionista) GE.getLista()[pos];
        }
        return null;
    }

    private boolean esNumeroEntero(String texto) {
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
    
    private void CargarTablas() {
        while (modelo.getRowCount() > 0) {
            modelo.removeRow(0);
        }
        if (this.GR == null) {
            return;
        }

        Reserva[] arreglo = this.GR.getReservas();
        int puntero = this.GR.getConta();

        for (int i = 0; i < puntero; i++) {
            Reserva r = arreglo[i];
            if (r != null) {
                String[] datos = new String[7];
                datos[0] = String.valueOf(r.getNumCorr());
                datos[1] = (r.getJugadorTitular() != null) ? r.getJugadorTitular().getNom() : "";
                datos[2] = (r.getCcancha() != null) ? r.getCcancha().getNombre() + " (" + r.getCcancha().getTipo() + ")" : "";
                datos[3] = (r.getRecepcionRegistro() != null) ? r.getRecepcionRegistro().getNom() : "";
                datos[4] = r.getHoraInicio();
                datos[5] = r.getDuracion() + " h";
                datos[6] = r.getEstado();
                modelo.addRow(datos);
            }
        }
    }

    private String diagnosticarRechazo(Cancha c, String horaInicio, int duracion) {
        if (c == null) {
            return "Debe seleccionar una cancha válida.";
        }
        if ("En Mantenimiento".equalsIgnoreCase(c.getEstado())) {
            return "La cancha seleccionada se encuentra En Mantenimiento.";
        }
        if (duracion < 1 || duracion > 3) {
            return "La duración debe ser entre 1 y 3 horas.";
        }
        if (horaInicio == null || !horaInicio.contains(":")) {
            return "Ingrese la hora de inicio en formato HH:mm (ej. 18:00).";
        }
        try {
            int h = Integer.parseInt(horaInicio.trim().split(":")[0]);
            if (h < 8 || h > 23 || (h + duracion) > 24) {
                return "El horario de atención es de 08:00 a 23:00 (sin pasar de las 24:00).";
            }
        } catch (NumberFormatException e) {
            return "Formato de hora inválido. Use HH:mm (ej. 19:00).";
        }
        return "La cancha ya tiene una reserva en ese horario (cruce de horario).";
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        Tjugadortitular = new javax.swing.JTextField();
        Thorainicio = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        Tduracion = new javax.swing.JTextField();
        CBcancha = new javax.swing.JComboBox<>();
        Bcrearreserva = new javax.swing.JButton();
        Beliminarreserva = new javax.swing.JButton();
        CBrecepcionista = new javax.swing.JComboBox<>();
        Bcerrarventana = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Jugador titular:");

        jLabel2.setText("Cancha:");

        jLabel5.setText("Recepcionista:");

        jLabel6.setText("Hora inicio:");

        Tjugadortitular.addActionListener(this::TjugadortitularActionPerformed);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jLabel3.setText("Duración (1 a 3) horas");

        Tduracion.addActionListener(this::TduracionActionPerformed);

        CBcancha.addActionListener(this::CBcanchaActionPerformed);

        Bcrearreserva.setText("Crear reserva");
        Bcrearreserva.addActionListener(this::BcrearreservaActionPerformed);

        Beliminarreserva.setText("Eliminar reserva");
        Beliminarreserva.addActionListener(this::BeliminarreservaActionPerformed);

        CBrecepcionista.addActionListener(this::CBrecepcionistaActionPerformed);

        Bcerrarventana.setText("Cerrar Ventana");
        Bcerrarventana.addActionListener(this::BcerrarventanaActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(2, 2, 2)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel2)
                            .addComponent(jLabel6)
                            .addComponent(jLabel3)
                            .addComponent(Bcrearreserva))))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(Tduracion, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Beliminarreserva)
                            .addComponent(Thorainicio, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(CBrecepcionista, 0, 101, Short.MAX_VALUE)
                            .addComponent(Tjugadortitular, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(CBcancha, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(47, 47, 47)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 452, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(Bcerrarventana)
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel1)
                                    .addComponent(Tjugadortitular, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(20, 20, 20)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel2)
                                    .addComponent(CBcancha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addComponent(CBrecepcionista, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel5))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(Thorainicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6))
                        .addGap(32, 32, 32)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(Tduracion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(Bcrearreserva)
                            .addComponent(Beliminarreserva)))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(Bcerrarventana)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TjugadortitularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TjugadortitularActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TjugadortitularActionPerformed

    private void TduracionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TduracionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TduracionActionPerformed

    private void CBcanchaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CBcanchaActionPerformed


    }//GEN-LAST:event_CBcanchaActionPerformed

    private void BeliminarreservaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BeliminarreservaActionPerformed
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una reserva de la tabla para cancelar.");
            return;
        }
        int numCorr = Integer.parseInt(modelo.getValueAt(fila, 0).toString());
        String horasTxt = JOptionPane.showInputDialog(this, "Ingrese horas de anticipación de la cancelación:", "24");
        if (horasTxt == null) {
            return;
        }
        if (!esNumeroEntero(horasTxt)) {
            JOptionPane.showMessageDialog(this, "Ingrese un número válido de horas.");
            return;
        }

        int horas = Integer.parseInt(horasTxt.trim());
        double devuelto = GR.cancelarreserva(numCorr, horas);
        if (devuelto < 0) {
            JOptionPane.showMessageDialog(this, "No se puede cancelar una reserva Finalizada o ya Cancelada.");
        } else {
            CargarTablas();
            JOptionPane.showMessageDialog(this, "Reserva cancelada y stock repuesto. Monto devuelto: S/ " + devuelto);
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BeliminarreservaActionPerformed

    private void BcrearreservaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BcrearreservaActionPerformed
        String dniTxt = Tjugadortitular.getText().trim();
        String horaInicio = Thorainicio.getText().trim();
        String durTxt = Tduracion.getText().trim();

        if (dniTxt.isEmpty() || horaInicio.isEmpty() || durTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos.");
            return;
        }
        if (!esNumeroEntero(dniTxt) || !esNumeroEntero(durTxt)) {
            JOptionPane.showMessageDialog(this, "DNI y Duración deben ser números enteros.");
            return;
        }

        int dni = Integer.parseInt(dniTxt);
        int posJug = GJ.buscarPosPorDni(dni);
        if (posJug == -1) {
            JOptionPane.showMessageDialog(this, "No existe un jugador registrado con ese DNI.");
            return;
        }
        Jugador titular = GJ.getLista()[posJug];

        Cancha cancha = obtenerCanchaSeleccionada();
        Recepcionista recep = obtenerRecepcionistaSeleccionado();
        if (cancha == null || recep == null) {
            JOptionPane.showMessageDialog(this, "Debe haber al menos una cancha y un recepcionista registrados.");
            return;
        }

        int duracion = Integer.parseInt(durTxt);
        Reserva nueva = GR.crearreserva(titular, cancha, recep, "Hoy", horaInicio, duracion);
        if (nueva == null) {
            JOptionPane.showMessageDialog(this, "No se pudo crear la reserva:\n" + diagnosticarRechazo(cancha, horaInicio, duracion));
            return;
        }

        CargarTablas();
        JOptionPane.showMessageDialog(this, "Reserva #" + nueva.getNumCorr() + " creada en estado Pendiente.");
        // TODO add your handling code here:
    }//GEN-LAST:event_BcrearreservaActionPerformed

    private void BcerrarventanaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BcerrarventanaActionPerformed
        dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_BcerrarventanaActionPerformed

    private void CBrecepcionistaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CBrecepcionistaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CBrecepcionistaActionPerformed

    /**
     * @param args the command line arguments
     */
    
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
  
        //</editor-fold>

        /* Create and display the form */
        public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FmGestiónReserva().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Bcerrarventana;
    private javax.swing.JButton Bcrearreserva;
    private javax.swing.JButton Beliminarreserva;
    private javax.swing.JComboBox<String> CBcancha;
    private javax.swing.JComboBox<String> CBrecepcionista;
    private javax.swing.JTextField Tduracion;
    private javax.swing.JTextField Thorainicio;
    private javax.swing.JTextField Tjugadortitular;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
