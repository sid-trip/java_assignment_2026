package nexuslan;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.Socket;

public class Client extends JFrame {

    private Socket socket;
    private BufferedReader bufferedReader;
    private BufferedWriter bufferedWriter;
    private String username;

    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;

    public Client(String username, String ipAddress, int port) {
        this.username = username;

        try {
            this.socket = new Socket(ipAddress, port);
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            bufferedWriter.write(username);
            bufferedWriter.newLine();
            bufferedWriter.flush();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error connecting to server!", "Connection Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }

        setupGUI();
        listenForMessages();
    }

    private void setupGUI() {
        setTitle("NexusLAN - " + username);
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        
        Color darkGray = new Color(45, 45, 45);
        Color lightGray = new Color(60, 60, 60);
        Color textColor = new Color(230, 230, 230);
        Font font = new Font("SansSerif", Font.PLAIN, 16);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setBackground(darkGray);
        chatArea.setForeground(textColor);
        chatArea.setFont(font);
        add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BorderLayout());
        
        messageField = new JTextField();
        messageField.setBackground(lightGray);
        messageField.setForeground(textColor);
        messageField.setFont(font);
        messageField.setCaretColor(Color.WHITE);
        
        sendButton = new JButton("Send");
        sendButton.setBackground(new Color(0, 120, 215));
        sendButton.setForeground(Color.WHITE);
        
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        ActionListener sendAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        };
        
        sendButton.addActionListener(sendAction);
        messageField.addActionListener(sendAction);
        
        setVisible(true);
    }

    public void sendMessage() {
        try {
            String message = messageField.getText();
            if (message.isEmpty()) return;

            chatArea.append("Me: " + message + "\n");

            bufferedWriter.write(username + ": " + message);
            bufferedWriter.newLine();
            bufferedWriter.flush();

            messageField.setText("");
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void listenForMessages() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String msgFromGroupChat;
                while (socket.isConnected()) {
                    try {
                        msgFromGroupChat = bufferedReader.readLine();
                        chatArea.append(msgFromGroupChat + "\n");
                    } catch (IOException e) {
                        e.printStackTrace();
                        break;
                    }
                }
            }
        }).start();
    }

    public static void main(String[] args) {
        String username = JOptionPane.showInputDialog("Enter your username for the group chat:");
        if (username != null && !username.isEmpty()) {
            new Client(username, "localhost", 1234); 
        }
    }
}