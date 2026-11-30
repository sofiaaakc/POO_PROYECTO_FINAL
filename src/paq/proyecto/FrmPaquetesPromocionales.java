/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package paq.proyecto;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author aleja APOLO APOLO APOLO
 */
public class FrmPaquetesPromocionales extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmPaquetesPromocionales.class.getName());
    private GestionServiciosAdic gestionServicios;
    private javax.swing.table.DefaultTableModel modelo;
    private ServicioAdicional[] serviciosSeleccionados;
    private int cantSeleccionados;
    /**
     * Creates new form FrmPaquetesPromocionales
     */
    public FrmPaquetesPromocionales() {
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        this.gestionServicios = new GestionServiciosAdic();
        serviciosSeleccionados = new ServicioAdicional[20];
        cantSeleccionados = 0;
        configurarTabla();
        cargarComboServicios();
        cargarTabla();
    }
    
    public FrmPaquetesPromocionales(GestionServiciosAdic gestionServicios) 
    {
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        this.gestionServicios = gestionServicios;
        serviciosSeleccionados = new ServicioAdicional[20];
        cantSeleccionados = 0;
        configurarTabla();
        cargarComboServicios();
        cargarTabla();
 }
    
    private void configurarTabla() {
        modelo = new DefaultTableModel();
        modelo.addColumn("Nombre");
        modelo.addColumn("Precio Cerrado");
        modelo.addColumn("Servicios Incluidos");
        this.jTPaqProm.setModel(modelo);
    }

    private void cargarTabla() 
    {
        modelo.setRowCount(0);
        for (int i = 0; i < gestionServicios.getContaP(); i++) {
            PaquetePromocional p = gestionServicios.getPaquete()[i];
            if (p != null) {
                String textoServ = "";
                ServicioAdicional[] arr = p.getServiIncluidos();
                if (arr != null) {
                    for (int j = 0; j < arr.length; j++) 
                    {
                        if (arr[j] != null) 
                        {
                            if (!textoServ.isEmpty()) 
                            {
                                textoServ = textoServ + ", ";
                            }
                            textoServ = textoServ + arr[j].getNombre();
                        }
                    }
                }
                modelo.addRow(new Object[]{
                    p.getNombre(),
                    p.getPrecioPromCerrado(),
                    textoServ
                });
            }
        }
    }
    
    private void cargarComboServicios() {
        this.jComboBoxServicios.removeAllItems();
        for (int i = 0; i < gestionServicios.getContaS(); i++) {
            ServicioAdicional s = gestionServicios.getServAdic()[i];
            if (s != null) {
                this.jComboBoxServicios.addItem(s.getCodigo() + " - " + s.getNombre() + " (Stock: " + s.getStockDispo() + ")");
            }
        }
    }

    private void actualizarEtiquetaSeleccionados() {
        if (cantSeleccionados == 0) {
            this.jLabelSeleccionados.setText("Servicios Seleccionados: Ninguno");
            return;
        }
        String texto = "";
        for (int i = 0; i < cantSeleccionados; i++) {
            if (serviciosSeleccionados[i] != null) {
                if (!texto.isEmpty()) {
                    texto = texto + ", ";
                }
                texto = texto + serviciosSeleccionados[i].getNombre();
            }
        }
        this.jLabelSeleccionados.setText("Servicios Seleccionados: " + texto);
    }

    private void limpiarSeleccionServicios() {
        for (int i = 0; i < cantSeleccionados; i++) {
            serviciosSeleccionados[i] = null;
        }
        cantSeleccionados = 0;
        actualizarEtiquetaSeleccionados();
    }

    private boolean esEnteroValido(String texto) {
        String t = texto.trim();
        if (t.isEmpty()) {
            return false;
        }
        for (int i = 0; i < t.length(); i++) {
            if (!Character.isDigit(t.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean esDecimalValido(String texto) {
        String t = texto.trim();
        if (t.isEmpty() || t.equals(".")) {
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
            } else if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    private ServicioAdicional[] obtenerServiciosDesdeTexto(String textoCodigos) {
        String limpio = textoCodigos.trim();
        if (limpio.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Ingrese al menos un código de servicio adicional (ejemplo: 1, 2).",
                "Servicios requeridos",
                JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        String[] partes = limpio.split(",");
        ServicioAdicional[] encontrados = new ServicioAdicional[partes.length];
        int cant = 0;

        for (int i = 0; i < partes.length; i++) {
            String codStr = partes[i].trim();
            if (!esEnteroValido(codStr)) {
                JOptionPane.showMessageDialog(
                    this,
                    "El código '" + codStr + "' no es un número entero válido.",
                    "Código inválido",
                    JOptionPane.WARNING_MESSAGE
                );
                return null;
            }

            int cod = Integer.parseInt(codStr);
            ServicioAdicional serv = gestionServicios.buscarServicioPorCodigo(cod);

            if (serv == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "No existe ningún servicio adicional con el código " + cod + ".",
                    "Servicio no encontrado",
                    JOptionPane.WARNING_MESSAGE
                );
                return null;
            }

            if (serv.getStockDispo() <= 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "El servicio '" + serv.getNombre() + "' (código " + cod + ") no tiene stock disponible.",
                    "Sin stock",
                    JOptionPane.WARNING_MESSAGE
                );
                return null;
            }

            for (int j = 0; j < cant; j++) {
                if (encontrados[j].getCodigo() == cod) {
                    JOptionPane.showMessageDialog(
                        this,
                        "El código " + cod + " está repetido en el mismo paquete.",
                        "Servicio repetido",
                        JOptionPane.WARNING_MESSAGE
                    );
                    return null;
                }
            }

            encontrados[cant] = serv;
            cant++;
        }

        ServicioAdicional[] resultado = new ServicioAdicional[cant];
        for (int i = 0; i < cant; i++) {
            resultado[i] = encontrados[i];
        }
        return resultado;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLNombre = new javax.swing.JLabel();
        TFNombre = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        TFPrecio = new javax.swing.JTextField();
        jLabelServDispo = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTPaqProm = new javax.swing.JTable();
        jBRegistro = new javax.swing.JButton();
        jBModificar = new javax.swing.JButton();
        jBBuscar = new javax.swing.JButton();
        jBEliminar = new javax.swing.JButton();
        jBCerrar = new javax.swing.JButton();
        jBActualizar = new javax.swing.JButton();
        jComboBoxServicios = new javax.swing.JComboBox<>();
        jBotonAgregarServ = new javax.swing.JButton();
        jBotonLimpiarServ = new javax.swing.JButton();
        jLabelSeleccionados = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jLNombre.setText("Nombre:");

        jLabel1.setText("Precio:");

        jLabelServDispo.setText("Servicios Disponibles:");

        jTPaqProm.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(jTPaqProm);

        jBRegistro.setText("Registrar");
        jBRegistro.addActionListener(this::jBRegistroActionPerformed);

        jBModificar.setText("Modificar");
        jBModificar.addActionListener(this::jBModificarActionPerformed);

        jBBuscar.setText("Buscar");
        jBBuscar.addActionListener(this::jBBuscarActionPerformed);

        jBEliminar.setText("Eliminar");
        jBEliminar.addActionListener(this::jBEliminarActionPerformed);

        jBCerrar.setText("Cerrar");
        jBCerrar.addActionListener(this::jBCerrarActionPerformed);

        jBActualizar.setText("Actualizar Tabla");
        jBActualizar.addActionListener(this::jBActualizarActionPerformed);

        jBotonAgregarServ.setText("Agregar Serv.");
        jBotonAgregarServ.addActionListener(this::jBotonAgregarServActionPerformed);

        jBotonLimpiarServ.setText("Limpiar Serv.");
        jBotonLimpiarServ.addActionListener(this::jBotonLimpiarServActionPerformed);

        jLabelSeleccionados.setText("Servicios Seleccionados: Ninguno");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLNombre)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(TFNombre))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(18, 18, 18)
                                .addComponent(TFPrecio))
                            .addComponent(jLabelServDispo)
                            .addComponent(jComboBoxServicios, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jBotonAgregarServ, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jBotonLimpiarServ, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jBActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 252, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jBBuscar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jBRegistro, javax.swing.GroupLayout.DEFAULT_SIZE, 123, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jBModificar, javax.swing.GroupLayout.DEFAULT_SIZE, 123, Short.MAX_VALUE)
                                    .addComponent(jBEliminar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(96, 96, 96)
                        .addComponent(jBCerrar))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabelSeleccionados)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 414, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLNombre)
                            .addComponent(TFNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(TFPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabelServDispo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBoxServicios, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jBotonLimpiarServ, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jBotonAgregarServ, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(5, 5, 5)
                        .addComponent(jLabelSeleccionados)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jBRegistro)
                            .addComponent(jBModificar))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jBBuscar)
                            .addComponent(jBEliminar))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jBActualizar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jBCerrar)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jBRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBRegistroActionPerformed
        if (this.TFNombre.getText().trim().isEmpty()
                || this.TFPrecio.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Complete el nombre y el precio promocional del paquete.",
                "Campos incompletos",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!esDecimalValido(this.TFPrecio.getText())) {
            JOptionPane.showMessageDialog(
                this,
                "Ingrese un precio promocional numérico válido.",
                "Precio inválido",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nombre = this.TFNombre.getText().trim();
        float precio = Float.parseFloat(this.TFPrecio.getText().trim());

        if (precio <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "El precio promocional debe ser mayor que 0.",
                "Precio inválido",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (gestionServicios.buscarPaqPorNombre(nombre) != null) {
            JOptionPane.showMessageDialog(
                this,
                "Ya existe un paquete promocional con el nombre '" + nombre + "'.",
                "Paquete duplicado",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (cantSeleccionados == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Agregue al menos un servicio al paquete con 'Agregar Serv.'.",
                "Servicios requeridos",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        ServicioAdicional[] incluidos = new ServicioAdicional[cantSeleccionados];
        for (int i = 0; i < cantSeleccionados; i++) {
            incluidos[i] = serviciosSeleccionados[i];
        }

        PaquetePromocional nuevo = new PaquetePromocional(nombre, incluidos, precio);
        boolean ok = gestionServicios.IngresarPaquete(nuevo);
        if (!ok) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudo registrar el paquete (capacidad máxima alcanzada).",
                "Error al registrar",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        limpiarSeleccionServicios();
        cargarTabla();
    }//GEN-LAST:event_jBRegistroActionPerformed

    private void jBModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBModificarActionPerformed
        if (this.TFNombre.getText().trim().isEmpty()
                || this.TFPrecio.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Complete el nombre y el precio promocional del paquete.",
                "Campos incompletos",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!esDecimalValido(this.TFPrecio.getText())) {
            JOptionPane.showMessageDialog(
                this,
                "Ingrese un precio promocional numérico válido.",
                "Precio inválido",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nombreActual = this.TFNombre.getText().trim();
        String nuevoNombre = nombreActual;
        float precio = Float.parseFloat(this.TFPrecio.getText().trim());

        if (precio <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "El precio promocional debe ser mayor que 0.",
                "Precio inválido",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (gestionServicios.buscarPaqPorNombre(nombreActual) == null) {
            JOptionPane.showMessageDialog(
                this,
                "No se encontró ningún paquete con el nombre '" + nombreActual + "'.",
                "Paquete no encontrado",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!nuevoNombre.equalsIgnoreCase(nombreActual)
                && gestionServicios.buscarPaqPorNombre(nuevoNombre) != null) {
            JOptionPane.showMessageDialog(
                this,
                "Ya existe otro paquete con el nombre '" + nuevoNombre + "'.",
                "Nombre duplicado",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (cantSeleccionados == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Agregue al menos un servicio al paquete con 'Agregar Serv.'.",
                "Servicios requeridos",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        ServicioAdicional[] incluidos = new ServicioAdicional[cantSeleccionados];
        for (int i = 0; i < cantSeleccionados; i++) {
            incluidos[i] = serviciosSeleccionados[i];
        }

        gestionServicios.ModificarPaquete(nombreActual, nuevoNombre, incluidos, precio);
        limpiarSeleccionServicios();
        cargarTabla();
    }//GEN-LAST:event_jBModificarActionPerformed

    private void jBBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBBuscarActionPerformed
        if (this.TFNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Ingrese el nombre del paquete que desea buscar.",
                "Campo vacío",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nombre = this.TFNombre.getText().trim();
        PaquetePromocional p = gestionServicios.buscarPaqPorNombre(nombre);

        if (p == null) {
            JOptionPane.showMessageDialog(
                this,
                "No se encontró ningún paquete con el nombre '" + nombre + "'.",
                "Paquete no encontrado",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        this.TFPrecio.setText("" + p.getPrecioPromCerrado());

        limpiarSeleccionServicios();
        ServicioAdicional[] arr = p.getServiIncluidos();
        if (arr != null) {
            for (int i = 0; i < arr.length; i++) {
                if (arr[i] != null && cantSeleccionados < serviciosSeleccionados.length) {
                    serviciosSeleccionados[cantSeleccionados] = arr[i];
                    cantSeleccionados++;
                }
            }
        }
        actualizarEtiquetaSeleccionados();
    }//GEN-LAST:event_jBBuscarActionPerformed

    private void jBEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBEliminarActionPerformed
        if (this.TFNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Ingrese el nombre del paquete que desea eliminar.",
                "Campo vacío",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nombre = this.TFNombre.getText().trim();

        if (gestionServicios.buscarPaqPorNombre(nombre) == null) {
            JOptionPane.showMessageDialog(
                this,
                "No se encontró ningún paquete con el nombre '" + nombre + "'.",
                "Paquete no encontrado",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        gestionServicios.EliminarPaquete(nombre);
        cargarTabla();
    }//GEN-LAST:event_jBEliminarActionPerformed

    private void jBActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBActualizarActionPerformed
        cargarComboServicios();
        cargarTabla();
    }//GEN-LAST:event_jBActualizarActionPerformed

    private void jBCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_jBCerrarActionPerformed

    private void jBotonAgregarServActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBotonAgregarServActionPerformed
        int indiceCombo = this.jComboBoxServicios.getSelectedIndex();
        if (indiceCombo < 0 || indiceCombo >= gestionServicios.getContaS()) {
            JOptionPane.showMessageDialog(
                this,
                "Seleccione un servicio adicional disponible.",
                "Sin selección",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        ServicioAdicional elegido = gestionServicios.getServAdic()[indiceCombo];
        if (elegido == null) {
            return;
        }

        if (elegido.getStockDispo() <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "El servicio '" + elegido.getNombre() + "' no tiene stock disponible.",
                "Sin stock",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        for (int i = 0; i < cantSeleccionados; i++) {
            if (serviciosSeleccionados[i] != null
                    && serviciosSeleccionados[i].getCodigo() == elegido.getCodigo()) {
                JOptionPane.showMessageDialog(
                    this,
                    "El servicio '" + elegido.getNombre() + "' ya fue agregado a este paquete.",
                    "Servicio repetido",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        if (cantSeleccionados >= serviciosSeleccionados.length) {
            JOptionPane.showMessageDialog(
                this,
                "Ya alcanzó el máximo de servicios por paquete.",
                "Límite alcanzado",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        serviciosSeleccionados[cantSeleccionados] = elegido;
        cantSeleccionados++;
        actualizarEtiquetaSeleccionados();
    }//GEN-LAST:event_jBotonAgregarServActionPerformed

    private void jBotonLimpiarServActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBotonLimpiarServActionPerformed
        limpiarSeleccionServicios();
    }//GEN-LAST:event_jBotonLimpiarServActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FrmPaquetesPromocionales().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField TFNombre;
    private javax.swing.JTextField TFPrecio;
    private javax.swing.JButton jBActualizar;
    private javax.swing.JButton jBBuscar;
    private javax.swing.JButton jBCerrar;
    private javax.swing.JButton jBEliminar;
    private javax.swing.JButton jBModificar;
    private javax.swing.JButton jBRegistro;
    private javax.swing.JButton jBotonAgregarServ;
    private javax.swing.JButton jBotonLimpiarServ;
    private javax.swing.JComboBox<String> jComboBoxServicios;
    private javax.swing.JLabel jLNombre;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabelSeleccionados;
    private javax.swing.JLabel jLabelServDispo;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTPaqProm;
    // End of variables declaration//GEN-END:variables
}
