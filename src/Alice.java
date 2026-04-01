import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class Alice extends Frame implements ActionListener, Runnable {

    // UI components
    TextField inputField;   // for typing message
    TextArea chatArea;     // to display chat
    Button sendButton;     // send button

    // Network components
    ServerSocket serverSocket; // server waits here
    Socket socket;             // connection socket
    DataInputStream dis;       // receive data
    DataOutputStream dos;      // send data

    Thread chatThread;         // thread to receive messages

    // Constructor
    public Alice() {

        // Create UI elements
        inputField = new TextField();
        chatArea = new TextArea();
        sendButton = new Button("Send");

        // Add action to button
        sendButton.addActionListener(this);

        // Layout setup (clean alignment)
        setLayout(new BorderLayout());

        add(chatArea, BorderLayout.CENTER);   // chat in center
        add(inputField, BorderLayout.NORTH);  // input at top
        add(sendButton, BorderLayout.SOUTH);  // button at bottom

        // Network setup
        try {
            serverSocket = new ServerSocket(12000); // start server
            socket = serverSocket.accept();         // wait for Bob

            // Streams for communication
            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());

        } catch (Exception e) {
            System.out.println("Server error");
        }

        // Thread to continuously receive messages
        chatThread = new Thread(this);
        chatThread.start();

        // Frame settings
        setTitle("Alice (Server)");
        setSize(400, 400);
        setVisible(true);
    }

    // When send button is clicked
    public void actionPerformed(ActionEvent e) {

        String msg = inputField.getText(); // get message

        chatArea.append("Alice: " + msg + "\n"); // show in UI
        inputField.setText(""); // clear input

        try {
            dos.writeUTF(msg); // send message
            dos.flush();       // ensure it's sent
        } catch (Exception ex) {
            System.out.println("Send error");
        }
    }

    // Thread method to receive messages
    public void run() {
        while (true) {
            try {
                String msg = dis.readUTF(); // receive message
                chatArea.append("Bob: " + msg + "\n"); // display
            } catch (Exception e) {
                System.out.println("Receive error");
            }
        }
    }

    public static void main(String[] args) {
        new Alice(); // start server
    }
}