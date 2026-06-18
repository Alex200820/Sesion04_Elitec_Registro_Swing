package vista;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import java.awt.Font;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import entidad.Concurso;
import model.ConcursoModel;
import util.ValidateUtil;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.List;

public class FrnConsultaConcurso extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField txtNombre;
	private JTextField txtDesde;
	private JTextField txtHasta;
	private JTable table;
	private JButton btnFiltrar;
	private JButton btnCancelar;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					UIManager.setLookAndFeel("com.jtattoo.plaf.acryl.AcrylLookAndFeel");
					FrnConsultaConcurso frame = new FrnConsultaConcurso();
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
	public FrnConsultaConcurso() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 689, 415);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblNewLabel = new JLabel("Consulta sobre Concurso");
		lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblNewLabel.setBounds(203, 25, 225, 26);
		contentPane.add(lblNewLabel);
		
		JLabel lblNombre = new JLabel("Nombre");
		lblNombre.setBounds(28, 77, 46, 14);
		contentPane.add(lblNombre);
		
		txtNombre = new JTextField();
		txtNombre.setBounds(121, 74, 150, 20);
		contentPane.add(txtNombre);
		txtNombre.setColumns(10);
		
		JLabel lblFechaConcursodesde = new JLabel("Fecha Concurso (desde)");
		lblFechaConcursodesde.setBounds(28, 112, 177, 14);
		contentPane.add(lblFechaConcursodesde);
		
		txtDesde = new JTextField();
		txtDesde.setColumns(10);
		txtDesde.setBounds(171, 109, 150, 20);
		contentPane.add(txtDesde);
		
		JLabel lblhasta = new JLabel("(hasta)");
		lblhasta.setBounds(391, 112, 68, 14);
		contentPane.add(lblhasta);
		
		txtHasta = new JTextField();
		txtHasta.setColumns(10);
		txtHasta.setBounds(469, 109, 150, 20);
		contentPane.add(txtHasta);
		
		btnFiltrar = new JButton("Filtrar");
		btnFiltrar.addActionListener(this);
		btnFiltrar.setBounds(206, 157, 89, 23);
		contentPane.add(btnFiltrar);
		
		btnCancelar = new JButton("Cancelar");
		btnCancelar.addActionListener(this);
		btnCancelar.setBounds(339, 157, 89, 23);
		contentPane.add(btnCancelar);
		
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(10, 191, 653, 174);
		contentPane.add(scrollPane);
		
		table = new JTable();
		table.setModel(new DefaultTableModel(
			new Object[][] {
			},
			new String[] {
				"C\u00F3digo", "Nombre", "Fecha Inicio", "Fecha Fin"
			}
		));
		scrollPane.setViewportView(table);

	}
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == btnCancelar) {
			do_btnCancelar_actionPerformed(e);
		}
		if (e.getSource() == btnFiltrar) {
			do_btnFiltrar_actionPerformed(e);
		}
	}
	protected void do_btnFiltrar_actionPerformed(ActionEvent e) {
		
		//1 Recibimos todos los parametros del formulario
		String nombre = txtNombre.getText();
		String desde = txtDesde.getText();
		String hasta = txtHasta.getText();
		
		//imprimir los parametros recibidos
		System.out.println("Parametros recibidos: ");
		System.out.println("Nombre: " + nombre);
		System.out.println("Desde: " + desde);
		System.out.println("Hasta: " + hasta);
		
		
		//2 Validacion
		if (!desde.isEmpty() && desde.matches(ValidateUtil.DATE_YYYY_MM_DD) == false) {
			JOptionPane.showMessageDialog(this,
					"La fecha de inicio(Desde) no es válida. Tiene que tener el formato YYYY-MM-DD");
			return;
		}
		
		if (!hasta.isEmpty() && hasta.matches(ValidateUtil.DATE_YYYY_MM_DD) == false) {
			JOptionPane.showMessageDialog(this,
					"La fecha de fin(Hasta) no es válida. Tiene que tener el formato YYYY-MM-DD");
			return;
		}
		
		//Fecha desde debe ser menor o igual a fecha hasta
		if (!desde.isEmpty() && !hasta.isEmpty()) {
			LocalDate fechaDesde = LocalDate.parse(desde);
			LocalDate fechaHasta = LocalDate.parse(hasta);
			
			if (fechaDesde.isAfter(fechaHasta)) {
				JOptionPane.showMessageDialog(this,
						"La fecha de inicio(Desde) no puede ser mayor a la fecha de fin(Hasta)");
				return;
			}
		}
		
		LocalDate fechaDesde = desde.isEmpty() ? LocalDate.parse("9999-01-01") : LocalDate.parse(desde);
		LocalDate fechaHasta = hasta.isEmpty() ? LocalDate.parse("9999-01-01") : LocalDate.parse(hasta);
		
		//3 Crear la clase model
		ConcursoModel objConcursoModel = new ConcursoModel();
		List<Concurso> lista = objConcursoModel.listaConcurso(nombre, fechaDesde, fechaHasta);
		
		//4 recorremos la lista
		DefaultTableModel model = (DefaultTableModel) table.getModel();
		model.setRowCount(0); // Limpiar la tabla antes de agregar nuevos datos
		
		for (Concurso c : lista) {
			Object[] rowData = {
					c.getIdConcurso(),
					c.getNombre(),
					c.getFechaInicio(),
					c.getFechaFin()
			};
			
			model.addRow(rowData);
		}
	}

	
	protected void do_btnCancelar_actionPerformed(ActionEvent e) {
		txtNombre.setText("");
		txtDesde.setText("");
		txtHasta.setText("");
		DefaultTableModel model = (DefaultTableModel) table.getModel();
		model.setRowCount(0); // Limpiar la tabla
	}
	
}
