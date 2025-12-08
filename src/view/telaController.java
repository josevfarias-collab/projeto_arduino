package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import com.fazecast.jSerialComm.SerialPort;

import java.io.InputStream;
import java.time.LocalTime;

public class telaController {

    @FXML private Label lblStatus;
    @FXML private Label lblData;
    @FXML private Label lblHora;

    @FXML private Button btnLigar;
    @FXML private Button btnDesligar;
    @FXML private Button btnConectar;
    @FXML private Button btnDesconectar;

    private SerialPort porta;
    private InputStream input;

    @FXML
    private void conectarArduino() {

        porta = SerialPort.getCommPort("COM5");
        porta.setBaudRate(9600);

        if (porta.openPort()) {
            System.out.println("Arduino conectado!");
            input = porta.getInputStream();

            lblStatus.setText("Conectado");
            lblData.setText(java.time.LocalDate.now().toString());
            lblHora.setText(LocalTime.now().withNano(0).toString());

            iniciarLeituraSerial();

        } else {
            lblStatus.setText("Erro ao conectar");
        }
    }

    private void iniciarLeituraSerial() {
        Thread t = new Thread(() -> {
            try {
                while (true) {
                    if (input.available() > 0) {
                        String msg = "";
                        while (input.available() > 0) {
                            msg += (char) input.read();
                        }

                        String mensagemFinal = msg.trim();
                        System.out.println("Arduino enviou: " + mensagemFinal);

                        javafx.application.Platform.runLater(() -> {
                            if (mensagemFinal.contains("Ligado")) {
                                lblStatus.setText("LED Ligado");
                            } else if (mensagemFinal.contains("Desligado")) {
                                lblStatus.setText("LED Desligado");
                            }

                            lblData.setText(java.time.LocalDate.now().toString());
                            lblHora.setText(LocalTime.now().withNano(0).toString());
                        });
                    }
                }
            } catch (Exception e) {
                System.out.println("Erro leitura serial: " + e.getMessage());
            }
        });

        t.setDaemon(true);
        t.start();
    }

    @FXML
    private void ligarArduino() {
        enviar("1");
    }

    @FXML
    private void desligarArduino() {
        enviar("0");
    }

    @FXML
    private void desconectarArduino() {
        if (porta != null && porta.isOpen()) {
            porta.closePort();
            lblStatus.setText("Desconectado");
        }
    }

    private void enviar(String comando) {
        if (porta != null && porta.isOpen()) {
            try {
                porta.getOutputStream().write(comando.getBytes());
                porta.getOutputStream().flush();
            } catch (Exception e) {
                System.out.println("Erro enviar: " + e.getMessage());
            }
        }
    }
}
