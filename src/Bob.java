import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class Bob extends Frame implements ActionListener, Runnable {

    // UI components
    TextField inputField;
    TextArea chatArea;
    Button sendButton;

    // Network components
    Socket socket;
    DataInputStream dis;
    DataOutputStream dos;

    Thread chatThread;

    public Bob() {

        // Create UI
        inputField = new TextField();
        chatArea = new TextArea();
        sendButton = new Button("Send");

        sendButton.addActionListener(this);

        // Layout
        setLayout(new BorderLayout());
        // Bottom panel
        Panel bottomPanel = new Panel();
        bottomPanel.setLayout(new BorderLayout());
        // Add components
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

// Add to frame
        add(bottomPanel, BorderLayout.SOUTH);


        add(chatArea, BorderLayout.CENTER);
        add(inputField, BorderLayout.NORTH);
        add(sendButton, BorderLayout.SOUTH);


        // Connect to server (Alice)
        try {
            socket = new Socket("localhost", 12000);

            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());

        } catch (Exception e) {
            System.out.println("Connection error");
        }

        // Start receiving thread
        chatThread = new Thread(this);
        chatThread.start();

        // Frame settings
        setTitle("Bob (Client)");
        setSize(400, 400);
        setVisible(true);
    }

    // Send message
    public void actionPerformed(ActionEvent e) {

        String msg = inputField.getText();

        chatArea.append("Bob: " + msg + "\n");
        inputField.setText("");

        try {
            dos.writeUTF(msg);
            dos.flush();
        } catch (Exception ex) {
            System.out.println("Send error");
        }
    }

    // Receive messages
    public void run() {
        while (true) {
            try {
                String msg = dis.readUTF();
                chatArea.append("Alice: " + msg + "\n");
            } catch (Exception e) {
                System.out.println("Receive error");
            }
        }
    }

    public static void main(String[] args) {
        new Bob(); // start client
    }
}