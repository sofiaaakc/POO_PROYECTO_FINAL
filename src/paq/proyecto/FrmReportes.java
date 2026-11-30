/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package paq.proyecto;

import javax.swing.table.DefaultTableModel;

/**
 *
 * @author ADM2
 */
public class FrmReportes extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmReportes.class.getName());
    private DefaultTableModel modelo;
    private GestionReservas GR;
    /**
     * Creates new form FrmReportes
     */
    public FrmReportes() {
        this(new GestionReservas());
    }
    
    public FrmReportes(GestionReservas gr) {
        initComponents();
        this.GR = (gr != null) ? gr : new GestionReservas();
        this.modelo = new DefaultTableModel();
        this.jTable1.setModel(modelo);
        Bocupacion.setSelected(true);
        CargarOcupacion();
    }
    
    private void prepararModelo(String[] columnas) {
        modelo.setRowCount(0);
        modelo.setColumnIdentifiers(columnas);
    }

    private void CargarOcupacion() {
        prepararModelo(new String[]{"Cancha", "Fecha", "Hora Inicio", "Duración (h)", "Estado"});
        Reserva[] arreglo = GR.getReservas();
        String[] datos = new String[5];

        for (int i = 0; i < GR.getConta(); i++) {
            Reserva r = arreglo[i];
            if (r != null && !"Cancelada".equalsIgnoreCase(r.getEstado())) {
                int cod = (r.getCcancha() != null) ? r.getCcancha().getCodigo() : 0;
                datos[0] = String.valueOf(cod);
                datos[1] = r.getFecha();
                datos[2] = r.getHoraInicio();
                datos[3] = String.valueOf(r.getDuracion());
                datos[4] = r.getEstado();
                modelo.addRow(datos);
            }
        }
    }

    private void CargarProductividad() {
        prepararModelo(new String[]{"N° Reserva", "Recepcionista", "Encargado", "Estado"});
        Reserva[] arreglo = GR.getReservas();
        String[] datos = new String[4];

        for (int i = 0; i < GR.getConta(); i++) {
            Reserva r = arreglo[i];
            if (r != null) {
                String recep = (r.getRecepcionRegistro() != null) ? r.getRecepcionRegistro().getNom() : "Sin asignar";
                String enc = (r.getEncargadoSupervision() != null) ? r.getEncargadoSupervision().getNom() : "Sin asignar";
                datos[0] = String.valueOf(r.getNumCorr());
                datos[1] = recep;
                datos[2] = enc;
                datos[3] = r.getEstado();
                modelo.addRow(datos);
            }
        }
    }

    private void CargarTopJugadores() {
        prepararModelo(new String[]{"DNI", "Jugador", "Reservas Finalizadas"});
        Reserva[] arreglo = GR.getReservas();
        int cant = GR.getConta();

        Jugador[] unicos = new Jugador[cant];
        int cantUnicos = 0;
        for (int i = 0; i < cant; i++) {
            Jugador j = (arreglo[i] != null) ? arreglo[i].getJugadorTitular() : null;
            if (j != null && j.getReserF() > 0) {
                boolean existe = false;
                for (int k = 0; k < cantUnicos; k++) {
                    if (unicos[k].getDni() == j.getDni()) {
                        existe = true;
                        break;
                    }
                }
                if (!existe) {
                    unicos[cantUnicos++] = j;
                }
            }
        }

        for (int i = 0; i < cantUnicos - 1; i++) {
            for (int k = 0; k < cantUnicos - 1 - i; k++) {
                if (unicos[k].getReserF() < unicos[k + 1].getReserF()) {
                    Jugador aux = unicos[k];
                    unicos[k] = unicos[k + 1];
                    unicos[k + 1] = aux;
                }
            }
        }

        String[] datos = new String[3];
        for (int i = 0; i < cantUnicos; i++) {
            datos[0] = String.valueOf(unicos[i].getDni());
            datos[1] = unicos[i].getNom() + " " + unicos[i].getApell();
            datos[2] = String.valueOf(unicos[i].getReserF());
            modelo.addRow(datos);
        }
    }

    private void CargarIngresos() {
        prepararModelo(new String[]{"N° Comp.", "Tipo", "Canchas", "Servicios", "Paquetes", "Total"});
        ComprobantePago[] comps = GR.getComprobantes();
        String[] datos = new String[6];

        for (int i = 0; i < GR.getContaCompro(); i++) {
            ComprobantePago c = comps[i];
            if (c != null && c.getReserva() != null) {
                Reserva r = c.getReserva();
                datos[0] = String.valueOf(c.getNumcorrelativo());
                datos[1] = c.getTipocompro();
                datos[2] = String.valueOf(r.calcularcostoalquiler());
                datos[3] = String.valueOf(r.calcularMontoServicios());
                datos[4] = String.valueOf(r.calcularMontoPaquetes());
                datos[5] = String.valueOf(c.getTotal());
                modelo.addRow(datos);
            }
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        Bactualizartabla = new javax.swing.JButton();
        Bcerrarventana = new javax.swing.JButton();
        Bocupacion = new javax.swing.JRadioButton();
        BProductividad = new javax.swing.JRadioButton();
        BTopJugadores = new javax.swing.JRadioButton();
        BIngresos = new javax.swing.JRadioButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(jTable1);

        Bactualizartabla.setText("Actualizar Tabla");
        Bactualizartabla.addActionListener(this::BactualizartablaActionPerformed);

        Bcerrarventana.setText("Cerrar Ventana");
        Bcerrarventana.addActionListener(this::BcerrarventanaActionPerformed);

        buttonGroup1.add(Bocupacion);
        Bocupacion.setText("Ocupacion");

        buttonGroup1.add(BProductividad);
        BProductividad.setText("Productividad");

        buttonGroup1.add(BTopJugadores);
        BTopJugadores.setText("TopJugadores");

        buttonGroup1.add(BIngresos);
        BIngresos.setText("Ingresos");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Bocupacion)
                    .addComponent(Bcerrarventana)
                    .addComponent(BProductividad)
                    .addComponent(BTopJugadores)
                    .addComponent(BIngresos))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 117, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Bactualizartabla, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 646, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(56, 56, 56)
                        .addComponent(Bocupacion)
                        .addGap(18, 18, 18)
                        .addComponent(BProductividad)
                        .addGap(18, 18, 18)
                        .addComponent(BTopJugadores)
                        .addGap(18, 18, 18)
                        .addComponent(BIngresos)))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Bactualizartabla)
                    .addComponent(Bcerrarventana))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BactualizartablaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BactualizartablaActionPerformed
        if (Bocupacion.isSelected()) {
            CargarOcupacion();
        } else if (BProductividad.isSelected()) {
            CargarProductividad();
        } else if (BTopJugadores.isSelected()) {
            CargarTopJugadores();
        } else if (BIngresos.isSelected()) {
            CargarIngresos();
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_BactualizartablaActionPerformed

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
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmReportes().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JRadioButton BIngresos;
    private javax.swing.JRadioButton BProductividad;
    private javax.swing.JRadioButton BTopJugadores;
    private javax.swing.JButton Bactualizartabla;
    private javax.swing.JButton Bcerrarventana;
    private javax.swing.JRadioButton Bocupacion;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
