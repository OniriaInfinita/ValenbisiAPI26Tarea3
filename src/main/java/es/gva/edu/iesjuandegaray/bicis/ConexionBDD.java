package es.gva.edu.iesjuandegaray.bicis;

//Añado imports para Conexión BBDD:
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import java.awt.EventQueue;

//Añado los imports que me faltan
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import net.miginfocom.swing.MigLayout;
import javax.swing.JTextField;
import com.jgoodies.forms.factories.DefaultComponentFactory;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JTextArea;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JTextPane;

import java.util.logging.Level;
import java.util.logging.Logger;


public class ConexionBDD extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField textFieldNEstaciones;
	private JTextArea textAreaDatos;
	private JLabel lblEstadoConexion;
	private JLabel lblAvisoAdd;
  

	//Declaramos la conexion a mysql
	
	private static Connection con;
	private static Statement s;
	private static DatosJSon dJSon; 
	private static int numEst = 3;
	
	private static final String driver="com.mysql.cj.jdbc.Driver";
	private static final String user="root";
	private static final String pass="alumnoalumno";
	private static final String url="jdbc:mysql://localhost:33306/valenbicibd";
	
	
	/**
	 * Launch the application.
	 */
	
	
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ConexionBDD frame = new ConexionBDD();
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
	public ConexionBDD() {
		
		dJSon = new DatosJSon(numEst); 
		
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 720, 421);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		
		//TEXT AREA
		textAreaDatos = new JTextArea();
		textAreaDatos.setBounds(189, 77, 431, 164);
		

		JScrollPane scrollPane = new JScrollPane(textAreaDatos);
		scrollPane.setBounds(189, 77, 431, 164);  // mismas coordenadas del textAreaDatos
		scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		contentPane.add(scrollPane);  // se añade el scrollPane, no el textArea directamente
		
		
		//TEXT FIELD
		textFieldNEstaciones = new JTextField();
		textFieldNEstaciones.setBounds(366, 21, 143, 20);
        contentPane.add(textFieldNEstaciones);
		textFieldNEstaciones.setColumns(10);
		textFieldNEstaciones.setText(""+numEst);
		
		//JLABEL 
		JLabel lblNewLabel = new JLabel("Introduce el número de estaciones a consultar");
		lblNewLabel.setBounds(57, 20, 299, 23);
		contentPane.add(lblNewLabel);
		
		JLabel lblNewLabel_1 = new JLabel("Obtener Datos de Estaciones:");
		lblNewLabel_1.setBounds(189, 52, 165, 23);
		contentPane.add(lblNewLabel_1);
		
		lblEstadoConexion = new JLabel("Estado Conexión:");
		lblEstadoConexion.setBounds(189, 252, 300, 23);
		contentPane.add(lblEstadoConexion);
		
		lblAvisoAdd = new JLabel("Primero Obtener Datos de Estaciones y Conectar con BDD");
		lblAvisoAdd.setBounds(189, 292, 450, 23);
		contentPane.add(lblAvisoAdd);
		
		
		//JBUTTON 
		
		// MOSTRAR DATOS EN TEXTAREA
		JButton btnNewButtonDatos = new JButton("Datos"); 
		btnNewButtonDatos.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				
				try {
			        numEst = Integer.parseInt(textFieldNEstaciones.getText().trim());
			        dJSon = new DatosJSon(numEst);
			        dJSon.mostrarDatos(numEst);
			        textAreaDatos.setText(dJSon.getDatos());
			        lblAvisoAdd.setText("Datos obtenidos. Ya puedes conectar y añadir a BDD.");
			    } catch (Exception ex) {
			        ex.printStackTrace();
			    }
			}
		});
		
		btnNewButtonDatos.addActionListener(new ActionListener() { 
			public void actionPerformed(ActionEvent e) {
				
			}
		});
		
		btnNewButtonDatos.setBounds(40, 64, 83, 23);
		contentPane.add(btnNewButtonDatos);
		
		
		//AÑADIR A BDD
		JButton btnNewButtonAdd = new JButton("Añadir a BDD");
		btnNewButtonAdd.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
			    if (con == null || dJSon == null) {
			        lblAvisoAdd.setText("Primero Obtener Datos y Conectar con BDD");
			        return;
			    }
			    try {
			        String[] values = dJSon.getValues();
			        for (int i = 0; i < values.length; i++) {
			            if (!values[i].isEmpty()) {
			                String sql = "INSERT INTO historico "
			                    + "(estacion_id, direccion, bicis_disponibles, anclajes_libres, estado_operativo) "
			                    + "VALUES " + values[i];
			                s.executeUpdate(sql);
			            }
			        }
			        lblAvisoAdd.setText("Datos insertados correctamente.");
			    } catch (SQLException ex) {
			        lblAvisoAdd.setText("Error: " + ex.getMessage());
			    }
			}
		});
		
		btnNewButtonAdd.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
			}
		});
		btnNewButtonAdd.setBounds(40, 289, 104, 29);
		contentPane.add(btnNewButtonAdd);
		
		//CONECTAR CON BDD
		JButton btnNewButtonConectar = new JButton("Conectar");
		btnNewButtonConectar.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
			    con = conector();
			    if (con != null) {
			        lblEstadoConexion.setText("Conexion establecida");
			    } else {
			        lblEstadoConexion.setText("Error de conexión");
			    }
			}
		});
		
		btnNewButtonConectar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
			}
			});
		
		btnNewButtonConectar.setBounds(40, 249, 104, 29);
		contentPane.add(btnNewButtonConectar);
		
		
		//CERRAR CONEXIÓN
		JButton btnNewButtonCerrarConex = new JButton("Cerrar Conexión");
		btnNewButtonCerrarConex.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
			    try {
			        if (s != null) s.close();
			        if (con != null) con.close();
			        lblEstadoConexion.setText("Conexión cerrada");
			    } catch (SQLException ex) {
			        ex.printStackTrace();
			    }
			}
		});
		
		btnNewButtonCerrarConex.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
			}
			});
		
		
		btnNewButtonCerrarConex.setBounds(199, 317, 131, 29);
		contentPane.add(btnNewButtonCerrarConex);

		//dJSon = new DatosJSon(numEst);
		textFieldNEstaciones.setText(""+numEst);
	}
	
	//AÑADO public Connection conector()
	
	public Connection conector() {
		// Reseteamos a null la conexion a la bd
		con=null;
		try{
		Class.forName(driver);
		// Nos conectamos a la bd
		con= (Connection) DriverManager.getConnection(url, user, pass);
		s = con.createStatement();
		return con;
		}
		// Si la conexion NO fue exitosa mostramos un mensaje de error
		catch (ClassNotFoundException | SQLException e){
		return null;
		}
		}
		}
