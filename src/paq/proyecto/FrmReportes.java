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
        prepararModelo(new String[]{"Cancha", "Horas Reservadas", "% Ocupación (15h/día)"});
        Reserva[] arreglo = GR.getReservas();
        int cant = GR.getConta();

        Cancha[] canchas = new Cancha[cant];
        int[] horasCancha = new int[cant];
        int totalCanchas = 0;

        for (int i = 0; i < cant; i++) {
            Reserva r = arreglo[i];
            if (r != null && r.getCcancha() != null && !"Cancelada".equalsIgnoreCase(r.getEstado())) {
                int pos = -1;
                for (int k = 0; k < totalCanchas; k++) {
                    if (canchas[k].getCodigo() == r.getCcancha().getCodigo()) {
                        pos = k;
                        break;
                    }
                }
                if (pos == -1) {
                    canchas[totalCanchas] = r.getCcancha();
                    horasCancha[totalCanchas] = r.getDuracion();
                    totalCanchas++;
                } else {
                    horasCancha[pos] += r.getDuracion();
                }
            }
        }

        int totalHoras = 0;
        for (int i = 0; i < totalCanchas; i++) {
            double porcentaje = (horasCancha[i] / 15.0) * 100.0; // 08:00 a 23:00 = 15h
            totalHoras += horasCancha[i];
            modelo.addRow(new String[]{
                canchas[i].getCodigo() + " - " + canchas[i].getNombre(),
                String.valueOf(horasCancha[i]),
                String.format("%.1f%%", porcentaje)
            });
        }
        modelo.addRow(new String[]{"TOTAL", String.valueOf(totalHoras), "-"});
    }

    private void CargarProductividad() {
        prepararModelo(new String[]{"DNI", "Empleado", "Rol", "Reservas Registradas / Partidos Supervisados"});
        Reserva[] arreglo = GR.getReservas();
        int cant = GR.getConta();

        Empleado[] emps = new Empleado[cant * 2];
        int[] conteo = new int[cant * 2];
        int totalEmps = 0;

        for (int i = 0; i < cant; i++) {
            Reserva r = arreglo[i];
            if (r != null) {
                if (r.getRecepcionRegistro() != null) {
                    totalEmps = acumularEmpleado(emps, conteo, totalEmps, r.getRecepcionRegistro());
                }
                if (r.getEncargadoSupervision() != null) {
                    totalEmps = acumularEmpleado(emps, conteo, totalEmps, r.getEncargadoSupervision());
                }
            }
        }

        int totalOperaciones = 0;
        for (int i = 0; i < totalEmps; i++) {
            totalOperaciones += conteo[i];
            modelo.addRow(new String[]{
                String.valueOf(emps[i].getDni()),
                emps[i].getNom() + " " + emps[i].getApell(),
                emps[i].getRol(),
                String.valueOf(conteo[i])
            });
        }
        modelo.addRow(new String[]{"-", "TOTAL OPERACIONES", "-", String.valueOf(totalOperaciones)});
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
                    if (unicos[k] != null && unicos[k].getDni() == j.getDni()) {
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
                if (unicos[k] != null && unicos[k + 1] != null
                        && unicos[k].getReserF() < unicos[k + 1].getReserF()) {
                    Jugador aux = unicos[k];
                    unicos[k] = unicos[k + 1];
                    unicos[k + 1] = aux;
                }
            }
        }

        int totalReservasFinalizadas = 0;
        for (int i = 0; i < cantUnicos; i++) {
            if (unicos[i] != null) {
                totalReservasFinalizadas += unicos[i].getReserF();
                modelo.addRow(new String[]{
                    String.valueOf(unicos[i].getDni()),
                    unicos[i].getNom() + " " + unicos[i].getApell(),
                    String.valueOf(unicos[i].getReserF())
                });
            }
        }
        modelo.addRow(new String[]{"-", "TOTAL FINALIZADAS", String.valueOf(totalReservasFinalizadas)});
    }

    private int acumularEmpleado(Empleado[] emps, int[] conteo, int totalEmps, Empleado e) {
        for (int k = 0; k < totalEmps; k++) {
            if (emps[k].getDni() == e.getDni()) {
                conteo[k]++;
                return totalEmps;
            }
        }
        emps[totalEmps] = e;
        conteo[totalEmps] = 1;
        return totalEmps + 1;
    }

    private void CargarIngresos() {
        prepararModelo(new String[]{"N° Comp.", "Tipo", "Canchas", "Servicios", "Paquetes", "Total (c/IGV)"});
        ComprobantePago[] comps = GR.getComprobantes();

        double sumCanchas = 0;
        double sumServicios = 0;
        double sumPaquetes = 0;
        double sumTotal = 0;

        for (int i = 0; i < GR.getContaCompro(); i++) {
            ComprobantePago c = comps[i];
            if (c != null && c.getReserva() != null) {
                Reserva r = c.getReserva();
                double mCancha = r.calcularcostoalquiler();
                double mServ = r.calcularMontoServicios();
                double mPaq = r.calcularMontoPaquetes();
                double mTot = c.getTotal();

                sumCanchas += mCancha;
                sumServicios += mServ;
                sumPaquetes += mPaq;
                sumTotal += mTot;

                modelo.addRow(new String[]{
                    String.valueOf(c.getNumcorrelativo()),
                    c.getTipocompro(),
                    String.format("%.2f", mCancha),
                    String.format("%.2f", mServ),
                    String.format("%.2f", mPaq),
                    String.format("%.2f", mTot)
                });
            }
        }
        modelo.addRow(new String[]{
            "-",
            "TOTALES",
            String.format("%.2f", sumCanchas),
            String.format("%.2f", sumServicios),
            String.format("%.2f", sumPaquetes),
            String.format("%.2f", sumTotal)
        });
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
