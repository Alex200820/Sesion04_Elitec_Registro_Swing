package vista;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import entidad.Pais;
import entidad.Proveedor;
import entidad.Tipo;
import model.PaisModel;
import model.ProveedorModel;
import model.TipoModel;
import util.ValidateUtil;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

import java.awt.Font;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.util.List;
import java.awt.event.ActionEvent;

public class FrnRegistroProveedor extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField txtNombre;
	private JTextField txtDni;
	private JButton btnRegistrar;
	private JComboBox<String> cboPais;
	private JComboBox<String> cboTipo;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					UIManager.setLookAndFeel("com.jtattoo.plaf.acryl.AcrylLookAndFeel");
					FrnRegistroProveedor frame = new FrnRegistroProveedor();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public FrnRegistroProveedor() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 569, 400);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblNewLabel = new JLabel("Registro Proveedor");
		lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblNewLabel.setBounds(196, 22, 215, 14);
		contentPane.add(lblNewLabel);
		
		JLabel lblNombre = new JLabel("Nombre");
		lblNombre.setBounds(25, 73, 46, 14);
		contentPane.add(lblNombre);
		
		txtNombre = new JTextField();
		txtNombre.setBounds(122, 70, 180, 20);
		contentPane.add(txtNombre);
		txtNombre.setColumns(10);
		
		JLabel lblDni = new JLabel("DNI:");
		lblDni.setBounds(25, 111, 46, 14);
		contentPane.add(lblDni);
		
		JLabel lblTipo = new JLabel("Tipo:");
		lblTipo.setBounds(25, 147, 46, 14);
		contentPane.add(lblTipo);
		
		JLabel lblPais = new JLabel("País:");
		lblPais.setBounds(25, 184, 46, 14);
		contentPane.add(lblPais);
		
		txtDni = new JTextField();
		txtDni.setColumns(10);
		txtDni.setBounds(122, 108, 180, 20);
		contentPane.add(txtDni);
		
		cboTipo = new JComboBox<String>();
		cboTipo.setBounds(122, 143, 182, 22);
		contentPane.add(cboTipo);
		
		cboPais = new JComboBox<String>();
		cboPais.setBounds(122, 180, 182, 22);
		contentPane.add(cboPais);
		
		btnRegistrar = new JButton("Registrar");
		btnRegistrar.addActionListener(this);
		btnRegistrar.setBounds(172, 229, 89, 23);
		contentPane.add(btnRegistrar);
		
		cargaTipo();
		cargaPais();

	}
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == btnRegistrar) {
			do_btnRegistrar_actionPerformed(e);
		}
	}
	protected void do_btnRegistrar_actionPerformed(ActionEvent e) {

		// 1 Capturar datos
		String nombre = txtNombre.getText();
		String dni = txtDni.getText();
		int indexTipo = cboTipo.getSelectedIndex();
		int indexPais = cboPais.getSelectedIndex();

		// 2 Validar datos
		if (nombre.matches(ValidateUtil.TEXTO_40) == false) {
			JOptionPane.showMessageDialog(this,
					"El nombre no es válido. Tiene que tener de 1 a 40 caracteres");
			return;
		}

		if (dni.matches(ValidateUtil.DNI) == false) {
			JOptionPane.showMessageDialog(this,
					"El DNI no es válido. Tiene que tener 8 dígitos");
			return;
		}

		if (indexTipo == 0) {
			JOptionPane.showMessageDialog(this,
					"Debe seleccionar un tipo");
			return;
		}

		if (indexPais == 0) {
			JOptionPane.showMessageDialog(this,
					"Debe seleccionar un país");
			return;
		}

		// 2.1 Validar DNI repetido
		ProveedorModel model = new ProveedorModel();
		boolean existeProveedor = model.existeProveedorPorDNI(dni);

		if (existeProveedor) {
			JOptionPane.showMessageDialog(this,
					"El DNI : " + dni + " ya existe. No se puede registrar el proveedor");
			return;
		}

		// 3 Crear objeto Tipo
		Tipo objTipo = new Tipo();
		objTipo.setIdTipo(
				Integer.parseInt(
						cboTipo.getSelectedItem().toString().split(" - ")[0]));

		// 4 Crear objeto Pais
		Pais objPais = new Pais();
		objPais.setIdPais(
				Integer.parseInt(
						cboPais.getSelectedItem().toString().split(" - ")[0]));

		// 5 Crear objeto Proveedor
		Proveedor proveedor = new Proveedor();
		proveedor.setNombre(nombre);
		proveedor.setDni(dni);
		proveedor.setFechaRegistro(LocalDateTime.now());
		proveedor.setFechaActualizacion(LocalDateTime.now());
		proveedor.setEstado(1);
		proveedor.setTipo(objTipo);
		proveedor.setPais(objPais);

		// 6 Registrar proveedor
		int resultado = model.insertaProveedor(proveedor);

		// 7 Mensaje
		if (resultado > 0) {
			JOptionPane.showMessageDialog(this,
					"Proveedor registrado correctamente");
		} else {
			JOptionPane.showMessageDialog(this,
					"Error al registrar proveedor");
		}
	}
	
	void cargaTipo() {

		// 1 llamar a TipoModel para obtener la lista
		TipoModel model = new TipoModel();
		List<Tipo> lista = model.listaTodos();

		// 2 cargar la lista en el combo
		DefaultComboBoxModel<String> cboModel = new DefaultComboBoxModel<String>();
		cboModel.addElement("[ Seleccione ]");

		for (Tipo t : lista) {
			cboModel.addElement(t.getIdTipo() + " - " + t.getDescripcion());
		}

		cboTipo.setModel(cboModel);

	}
	
	void cargaPais() {

		// 1 llamar a PaisModel para obtener la lista
		PaisModel model = new PaisModel();
		List<Pais> lista = model.listaTodos();

		// 2 cargar la lista en el combo
		DefaultComboBoxModel<String> cboModel = new DefaultComboBoxModel<String>();
		cboModel.addElement("[ Seleccione ]");

		for (Pais p : lista) {
			cboModel.addElement(p.getIdPais() + " - " + p.getNombre());
		}

		cboPais.setModel(cboModel);

	}
}
