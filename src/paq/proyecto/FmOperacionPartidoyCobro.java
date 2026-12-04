/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package paq.proyecto;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author GONZALO
 */


public class FmOperacionPartidoyCobro extends javax.swing.JFrame {

    private DefaultTableModel modeloReservas;
    private DefaultTableModel modeloComprobantes;
    private GestionReservas GR;
    private GestionEmpleados GE;
    private GestionJugadores GJ;
    private GestionServiciosAdic GA;

    public FmOperacionPartidoyCobro() {
        this(new GestionReservas(), new GestionEmpleados(), new GestionJugadores(), new GestionServiciosAdic());
    }

    public FmOperacionPartidoyCobro(GestionReservas GR, GestionEmpleados GE, GestionJugadores GJ, GestionServiciosAdic GA) {
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        this.GR = (GR != null) ? GR : new GestionReservas();
        this.GE = (GE != null) ? GE : new GestionEmpleados();
        this.GJ = (GJ != null) ? GJ : new GestionJugadores();
        this.GA = (GA != null) ? GA : new GestionServiciosAdic();

        jTextField1.setText("");

        modeloReservas = new DefaultTableModel();
        modeloReservas.addColumn("N°");
        modeloReservas.addColumn("Titular");
        modeloReservas.addColumn("Cancha");
        modeloReservas.addColumn("Horario");
        modeloReservas.addColumn("Ítems");
        modeloReservas.addColumn("Incidencias");
        modeloReservas.addColumn("Adelanto");
        modeloReservas.addColumn("Estado");
        jTable1.setModel(modeloReservas);

        modeloComprobantes = new DefaultTableModel();
        modeloComprobantes.addColumn("N° Comp.");
        modeloComprobantes.addColumn("Tipo");
        modeloComprobantes.addColumn("Reserva #");
        modeloComprobantes.addColumn("Subtotal");
        modeloComprobantes.addColumn("IGV");
        modeloComprobantes.addColumn("Total");
        modeloComprobantes.addColumn("Saldo Pagado");
        jTable2.setModel(modeloComprobantes);

        cargarCombos();
        CargarTablas();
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
    
    private boolean esNumeroDecimal(String texto) {
        if (texto == null) {
            return false;
        }
        String t = texto.trim();
        if (t.isEmpty() || ".".equals(t)) {
            return false;
        }
        int puntos = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '.') {
                puntos++;
                if (puntos > 1) {
                    return false;
                }
            } else if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
    
    private void cargarCombos() {
        jComboBox1.removeAllItems();
        Empleado[] empleados = GE.getLista();
        for (int i = 0; i < GE.getConta(); i++) {
            if (empleados[i] != null && empleados[i] instanceof EncargadoCancha) {
                jComboBox1.addItem(empleados[i].getDni() + " - " + empleados[i].getNom());
            }
        }jComboBox2.removeAllItems();
        ServicioAdicional[] servicios = GA.getServAdic();
        for (int i = 0; i < GA.getContaS(); i++) {
            if (servicios[i] != null) {
                jComboBox2.addItem("S - " + servicios[i].getCodigo() + " - " + servicios[i].getNombre()
                        + " (Stock: " + servicios[i].getStockDispo() + ")");
            }
        }
        PaquetePromocional[] paquetes = GA.getPaquete();
        for (int i = 0; i < GA.getContaP(); i++) {
            if (paquetes[i] != null) {
                jComboBox2.addItem("P - " + paquetes[i].getNombre());
            }
        }

        jComboBox3.removeAllItems();
        jComboBox3.addItem("Boleta");
        jComboBox3.addItem("Factura");
    }

    private void CargarTablas() {
        while (modeloReservas.getRowCount() > 0) {
            modeloReservas.removeRow(0);
        }
        if (this.GR == null) {
            return;
        }

        Reserva[] arreglo = this.GR.getReservas();
        int puntero = this.GR.getConta();

        for (int i = 0; i < puntero; i++) {
            Reserva r = arreglo[i];
            if (r != null) {
                String[] fila = new String[8];
                fila[0] = String.valueOf(r.getNumCorr());
                fila[1] = (r.getJugadorTitular() != null) ? r.getJugadorTitular().getNom() : "";
                fila[2] = (r.getCcancha() != null) ? r.getCcancha().getNombre() : "";
                fila[3] = r.getHoraInicio() + " (" + r.getDuracion() + "h)";
                fila[4] = String.valueOf(r.calculartotalitems());
                fila[5] = String.valueOf(r.calculartotalincidencias());
                fila[6] = String.valueOf(r.getAdelantopagado());
                fila[7] = r.getEstado();
                modeloReservas.addRow(fila);
            }
        }
    }
    
    private Reserva obtenerReservaIngresada() {
        String txtNum = jTextField1.getText().trim();
        if (!esNumeroEntero(txtNum)) {
            JOptionPane.showMessageDialog(this, "Ingrese o seleccione un Número de Reserva válido.");
            return null;
        }
        int numCorr = Integer.parseInt(txtNum);
        Reserva[] arreglo = GR.getReservas();
        for (int i = 0; i < GR.getConta(); i++) {
            if (arreglo[i] != null && arreglo[i].getNumCorr() == numCorr) {
                return arreglo[i];
            }
        }
        JOptionPane.showMessageDialog(this, "No se encontró la reserva #" + numCorr + ".");
        return null;
    }

    private EncargadoCancha obtenerEncargadoSeleccionado() {
        Object sel = jComboBox1.getSelectedItem();
        if (sel == null) {
            return null;
        }
        String dniTxt = sel.toString().split(" - ")[0].trim();
        if (!esNumeroEntero(dniTxt)) {
            return null;
        }
        int dni = Integer.parseInt(dniTxt);
        int pos = GE.buscarPosPorDni(dni);
        if (pos != -1 && GE.getLista()[pos] instanceof EncargadoCancha) {
            return (EncargadoCancha) GE.getLista()[pos];
        }
        return null;
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jTextField1 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        Bconfirmaradelanto = new javax.swing.JButton();
        Bcerrarventana = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jRadioButton1 = new javax.swing.JRadioButton();
        jTextField2 = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jTextField6 = new javax.swing.JTextField();
        jButton5 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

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

        jTextField1.setText(" ");
        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jLabel4.setText("Numero Reserva");

        jLabel5.setText("Monto Adelanto");

        jLabel6.setText("DNI participante");

        jLabel7.setText("Servicio/Paquete");

        Bconfirmaradelanto.setText("Confirmar Adelanto");
        Bconfirmaradelanto.addActionListener(this::BconfirmaradelantoActionPerformed);

        Bcerrarventana.setText("Cerrar Ventana");
        Bcerrarventana.addActionListener(this::BcerrarventanaActionPerformed);

        jButton1.setText("Agregar Participante");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setText("Agregar Item");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jLabel1.setText("Encargado Cancha");

        jButton3.setText("Iniciar Partido");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jRadioButton1.setText("Incidencia");

        jTextField2.addActionListener(this::jTextField2ActionPerformed);

        jLabel2.setText("Monto");

        jButton4.setText("Registrar incidencia");
        jButton4.addActionListener(this::jButton4ActionPerformed);

        jLabel3.setText("Tipo comprobante");

        jLabel8.setText("RUC");

        jLabel9.setText("Razon Social");

        jButton5.setText("Finalizar partido y emitir comprobante");
        jButton5.addActionListener(this::jButton5ActionPerformed);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTable2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel9)
                            .addComponent(jLabel8))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton5))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addGap(18, 18, 18)
                                .addComponent(jTextField3))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addGap(18, 18, 18)
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel7)
                                    .addComponent(jLabel1))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jComboBox2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jRadioButton1)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(26, 26, 26)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(Bconfirmaradelanto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addComponent(jButton2))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jButton3)
                                .addGap(39, 39, 39))
                            .addComponent(jButton4, javax.swing.GroupLayout.Alignment.LEADING)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(18, 18, 18)
                        .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(Bcerrarventana))
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 572, Short.MAX_VALUE)
                    .addComponent(jScrollPane2))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Bconfirmaradelanto))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton1))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7)
                            .addComponent(jButton2))
                        .addGap(23, 23, 23)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton3))
                        .addGap(28, 28, 28))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jRadioButton1)
                            .addComponent(jLabel2)
                            .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton4))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(30, 30, 30)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel3)
                                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(25, 25, 25)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel8)
                                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel9)
                                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(92, 92, 92)
                                .addComponent(jButton5)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(Bcerrarventana))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed
    
    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {
        int fila = jTable1.getSelectedRow();
        if (fila != -1) {
            jTextField1.setText(modeloReservas.getValueAt(fila, 0).toString());
        }
    }
    
    private void BconfirmaradelantoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BconfirmaradelantoActionPerformed
        Reserva r = obtenerReservaIngresada();
        if (r == null) {
            return;
        }
        String montoTxt = jTextField3.getText().trim();
        if (!esNumeroDecimal(montoTxt)) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto de adelanto numérico válido.");
            return;
        }
        double monto = Double.parseDouble(montoTxt);
        double minimo = (r.calcularcostoalquiler() + r.calculartotalitems()) * 0.5;

        if (!GR.confirmaradelanto(r.getNumCorr(), monto)) {
            JOptionPane.showMessageDialog(this, "No se pudo confirmar: la reserva debe estar Pendiente y el adelanto mínimo es S/ " + minimo);
            return;
        }

        CargarTablas();
        JOptionPane.showMessageDialog(this, "Reserva #" + r.getNumCorr() + " Confirmada con adelanto de S/ " + monto);
    
        // TODO add your handling code here:
    }//GEN-LAST:event_BconfirmaradelantoActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        Reserva r = obtenerReservaIngresada();
        if (r == null) {
            return;
        }
        String dniTxt = jTextField4.getText().trim();
        if (!esNumeroEntero(dniTxt)) {
            JOptionPane.showMessageDialog(this, "Ingrese un DNI de participante válido.");
            return;
        }
        int dni = Integer.parseInt(dniTxt);
        int pos = GJ.buscarPosPorDni(dni);
        if (pos == -1) {
            JOptionPane.showMessageDialog(this, "No existe un jugador registrado con DNI " + dni + ".");
            return;
        }

        Jugador j = GJ.getLista()[pos];
        if (!r.agregarParticipante(j)) {
            JOptionPane.showMessageDialog(this, "No se pudo agregar: capacidad máxima de la cancha alcanzada o reserva cerrada/cancelada.");
            return;
        }

        jTextField4.setText("");
        JOptionPane.showMessageDialog(this, "Participante " + j.getNom() + " agregado (" + r.getCantParticipantes() + " registrados).");
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        Reserva r = obtenerReservaIngresada();
        if (r == null) {
            return;
        }
        Object sel = jComboBox2.getSelectedItem();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "No hay servicios ni paquetes disponibles.");
            return;
        }

        String texto = sel.toString();
        Facturable item = null;

        if (texto.startsWith("S - ")) {
            String codTxt = texto.split(" - ")[1].trim();
            if (esNumeroEntero(codTxt)) {
                item = GA.buscarServicioPorCodigo(Integer.parseInt(codTxt));
            }
        } else if (texto.startsWith("P - ")) {
            String nombrePaq = texto.substring(4).trim();
            item = GA.buscarPaqPorNombre(nombrePaq);
        }

        if (item == null || !r.agregarItem(item)) {
            JOptionPane.showMessageDialog(this, "No se pudo agregar el ítem: stock agotado o reserva cerrada/cancelada.");
            return;
        }

        cargarCombos();
        CargarTablas();
        JOptionPane.showMessageDialog(this, "Ítem agregado correctamente y stock actualizado.");
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        Reserva r = obtenerReservaIngresada();
        if (r == null) {
            return;
        }
        EncargadoCancha enc = obtenerEncargadoSeleccionado();
        if (enc == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un Encargado de Cancha.");
            return;
        }
        if (!"Confirmada".equals(r.getEstado())) {
            JOptionPane.showMessageDialog(this, "Solo se puede iniciar un partido cuya reserva esté Confirmada (Estado actual: " + r.getEstado() + ").");
            return;
        }

        r.iniciarPartido(enc);
        CargarTablas();
        JOptionPane.showMessageDialog(this, "Partido iniciado. Cancha ahora Ocupada.");
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        Reserva r = obtenerReservaIngresada();
        if (r == null) {
            return;
        }
        if (!jRadioButton1.isSelected()) {
            JOptionPane.showMessageDialog(this, "Marque la casilla 'Incidencia' antes de registrar.");
            return;
        }
        if (!"En Juego".equals(r.getEstado())) {
            JOptionPane.showMessageDialog(this, "Solo se pueden registrar incidencias cuando el partido está En Juego.");
            return;
        }
        String montoTxt = jTextField2.getText().trim();
        if (!esNumeroDecimal(montoTxt)) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto de cargo válido para la incidencia.");
            return;
        }

        double monto = Double.parseDouble(montoTxt);
        Incidencia inc = new Incidencia("Incidencia en partido", monto);

        if (!r.agregarIncidencia(inc)) {
            JOptionPane.showMessageDialog(this, "No se pudo registrar la incidencia (límite alcanzado o reserva cerrada).");
            return;
        }

        jTextField2.setText("");
        jRadioButton1.setSelected(false);
        CargarTablas();
        JOptionPane.showMessageDialog(this, "Incidencia registrada por S/ " + monto);
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        Reserva r = obtenerReservaIngresada();
        if (r == null) {
            return;
        }
        if (!"En Juego".equals(r.getEstado())) {
            JOptionPane.showMessageDialog(this, "El partido debe estar En Juego para poder finalizarlo y emitir comprobante.");
            return;
        }

        String tipo = (jComboBox3.getSelectedItem() != null) ? jComboBox3.getSelectedItem().toString() : "Boleta";
        String ruc = jTextField5.getText().trim();
        String razonSocial = jTextField6.getText().trim();

        if ("Factura".equalsIgnoreCase(tipo) && (ruc.isEmpty() || razonSocial.isEmpty())) {
            JOptionPane.showMessageDialog(this, "Para emitir Factura debe ingresar RUC y Razón Social.");
            return;
        }

        ComprobantePago comp = GR.finalizaryemitircompro(r.getNumCorr(), tipo, ruc, razonSocial);
        if (comp == null) {
            JOptionPane.showMessageDialog(this, "No se pudo emitir el comprobante. Verifique el estado de la reserva y los datos.");
            return;
        }

        String[] filaComp = new String[7];
        filaComp[0] = String.valueOf(comp.getNumcorrelativo());
        filaComp[1] = comp.getTipocompro();
        filaComp[2] = String.valueOf(r.getNumCorr());
        filaComp[3] = String.format("%.2f", comp.getSubtotal());
        filaComp[4] = String.format("%.2f", comp.getIgv());
        filaComp[5] = String.format("%.2f", comp.getTotal());
        filaComp[6] = String.format("%.2f", comp.getSaldoapagar());
        modeloComprobantes.addRow(filaComp);

        CargarTablas();
        JOptionPane.showMessageDialog(this, "Partido finalizado y " + comp.getTipocompro() + " #" + comp.getNumcorrelativo() + " emitida.\n"
                + "Subtotal: S/ " + String.format("%.2f", comp.getSubtotal()) + "\n"
                + "IGV (18%): S/ " + String.format("%.2f", comp.getIgv()) + "\n"
                + "Total: S/ " + String.format("%.2f", comp.getTotal()) + "\n"
                + "Adelanto descontado: S/ " + String.format("%.2f", comp.getAdelantodescontado()) + "\n"
                + "Saldo a pagar: S/ " + String.format("%.2f", comp.getSaldoapagar()));
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton5ActionPerformed

    private void BcerrarventanaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BcerrarventanaActionPerformed
        dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_BcerrarventanaActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
      
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FmOperacionPartidoyCobro().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Bcerrarventana;
    private javax.swing.JButton Bconfirmaradelanto;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    // End of variables declaration//GEN-END:variables
}
