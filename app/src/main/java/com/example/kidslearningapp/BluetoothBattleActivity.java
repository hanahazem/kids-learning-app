package com.example.kidslearningapp;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

public class BluetoothBattleActivity extends AppCompatActivity {

    // Bluetooth variables
    private BluetoothAdapter bluetoothAdapter; //turn b on, discover devices, and connect
    private BluetoothSocket bluetoothSocket; //creates connection between 2 phones
    private BluetoothDevice bluetoothDevice; //represents another phone
    private ConnectedThread connectedThread;

    // UI components
    private TextView statusText;
    private Button hostButton, joinButton, discoverButton, questionButton;
    private ListView deviceList;
    private ArrayAdapter<String> deviceArrayAdapter;
    private ArrayList<String> deviceNames;
    private ArrayList<BluetoothDevice> bluetoothDevices;

    // Game variables
    private boolean isHost = false;
    private boolean isConnected = false;
    private int myScore = 0;
    private int opponentScore = 0;
    private TextView scoreText;

    // Unique UUID for your app (generate your own)
    private static final UUID MY_UUID = UUID.fromString("12345678-1234-1234-1234-123456789012");
    private static final String APP_NAME = "KidsLearningBattle";

    // Handler for updating UI from background threads
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth_battle);

        // Initialize UI
        statusText = findViewById(R.id.statusText);
        hostButton = findViewById(R.id.hostButton);
        joinButton = findViewById(R.id.joinButton);
        discoverButton = findViewById(R.id.discoverButton);
        questionButton = findViewById(R.id.questionButton);
        deviceList = findViewById(R.id.deviceList);
        scoreText = findViewById(R.id.scoreText);

        deviceNames = new ArrayList<>();
        bluetoothDevices = new ArrayList<>();
        deviceArrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, deviceNames);
        deviceList.setAdapter(deviceArrayAdapter);

        // Check Bluetooth permission
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Request permissions if needed
        requestBluetoothPermissions();

        // Set button click listeners
        hostButton.setOnClickListener(v -> startHosting());
        joinButton.setOnClickListener(v -> {
            isHost = false;
            statusText.setText("Looking for paired devices...");
            discoverDevices(); // This will now show devices AND handle clicks
            hostButton.setEnabled(false);
            joinButton.setEnabled(false);
            questionButton.setEnabled(false); // Disable until connected
        });
        discoverButton.setOnClickListener(v -> discoverDevices());
        questionButton.setOnClickListener(v -> sendQuestion());

        // Question button initially disabled until connected
        questionButton.setEnabled(false);

        // Register broadcast receiver for discovering devices
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        registerReceiver(receiver, filter);
    }

    private void requestBluetoothPermissions() {
        String[] permissions = {
                android.Manifest.permission.BLUETOOTH_SCAN,
                android.Manifest.permission.BLUETOOTH_CONNECT,
                android.Manifest.permission.ACCESS_FINE_LOCATION
        };

        ArrayList<String> permissionsToRequest = new ArrayList<>();
        for (String perm : permissions) {
            if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(perm);
            }
        }

        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsToRequest.toArray(new String[0]), 100);
        } else {
            enableBluetooth();
        }
    }

    private void enableBluetooth() {
        if (!bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, 101);
        }
    }

    private void startHosting() {
        isHost = true;
        statusText.setText("Hosting game... Waiting for player");
        hostButton.setEnabled(false);
        joinButton.setEnabled(false);

        // Start server thread
        AcceptThread acceptThread = new AcceptThread();
        acceptThread.start();
    }

    private void startDiscovery() {
        statusText.setText("Searching for games...");
        hostButton.setEnabled(false);
        joinButton.setEnabled(false);
        discoverDevices();
    }

    private void discoverDevices() {
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.BLUETOOTH_CONNECT}, 201);
            return;
        }

        deviceNames.clear();
        bluetoothDevices.clear();

        // Get all paired devices
        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();

        if (pairedDevices.size() > 0) {
            for (BluetoothDevice device : pairedDevices) {
                deviceNames.add(device.getName() + " (Paired)");
                bluetoothDevices.add(device);
            }
            deviceArrayAdapter.notifyDataSetChanged();
            statusText.setText("Found " + pairedDevices.size() + " devices. Tap one to connect!");
        } else {
            statusText.setText("No paired devices found");
        }

        // IMPORTANT: Set the click listener for the list
        deviceList.setOnItemClickListener((parent, view, position, id) -> {
            BluetoothDevice selectedDevice = bluetoothDevices.get(position);
            statusText.setText("Connecting to " + selectedDevice.getName() + "...");

            // Stop discovery if running
            if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED) {
                bluetoothAdapter.cancelDiscovery();
            }

            // Connect to the selected device
            ConnectThread connectThread = new ConnectThread(selectedDevice);
            connectThread.start();
        });
    }

    // Broadcast receiver for finding devices
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null && !deviceNames.contains(device.getName())) {
                    deviceNames.add(device.getName());
                    bluetoothDevices.add(device);
                    deviceArrayAdapter.notifyDataSetChanged();
                }
            }
        }
    };

    // Thread to accept incoming connections (Host)
    private class AcceptThread extends Thread {
        private final BluetoothServerSocket serverSocket;

        public AcceptThread() {
            BluetoothServerSocket tmp = null;
            try {
                if (ActivityCompat.checkSelfPermission(BluetoothBattleActivity.this, android.Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                    tmp = bluetoothAdapter.listenUsingRfcommWithServiceRecord(APP_NAME, MY_UUID);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            serverSocket = tmp;
        }

        public void run() {
            BluetoothSocket socket = null;
            while (true) {
                try {
                    socket = serverSocket.accept();
                } catch (IOException e) {
                    break;
                }
                if (socket != null) {
                    // Connected successfully
                    mainHandler.post(() -> {
                        statusText.setText("Player connected! Ready to battle!");
                        isConnected = true;
                        questionButton.setEnabled(true);
                    });
                    connectedThread = new ConnectedThread(socket);
                    connectedThread.start();
                    try {
                        serverSocket.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    break;
                }
            }
        }
    }

    // Thread to connect as client
    private class ConnectThread extends Thread {
        private final BluetoothSocket socket;
        private final BluetoothDevice device;

        public ConnectThread(BluetoothDevice device) {
            this.device = device;
            BluetoothSocket tmp = null;
            try {
                if (ActivityCompat.checkSelfPermission(BluetoothBattleActivity.this, android.Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                    tmp = device.createRfcommSocketToServiceRecord(MY_UUID);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            socket = tmp;
        }

        public void run() {
            if (ActivityCompat.checkSelfPermission(BluetoothBattleActivity.this, android.Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED) {
                bluetoothAdapter.cancelDiscovery();
            }

            try {
                socket.connect();
                mainHandler.post(() -> {
                    statusText.setText("Connected to host! Ready to battle!");
                    isConnected = true;
                    questionButton.setEnabled(true);
                    hostButton.setEnabled(false);
                    joinButton.setEnabled(false);
                });
                connectedThread = new ConnectedThread(socket);
                connectedThread.start();
            } catch (IOException e) {
                mainHandler.post(() -> {
                    statusText.setText("Connection failed");
                    hostButton.setEnabled(true);
                    joinButton.setEnabled(true);
                });
                try {
                    socket.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    // Thread for sending/receiving data
    private class ConnectedThread extends Thread {
        private final BluetoothSocket socket;
        private final InputStream inputStream;
        private final OutputStream outputStream;

        public ConnectedThread(BluetoothSocket socket) {
            this.socket = socket;
            InputStream tmpIn = null;
            OutputStream tmpOut = null;
            try {
                tmpIn = socket.getInputStream();
                tmpOut = socket.getOutputStream();
            } catch (IOException e) {
                e.printStackTrace();
            }
            inputStream = tmpIn;
            outputStream = tmpOut;
        }

        public void run() {
            byte[] buffer = new byte[1024];
            int bytes;

            while (true) {
                try {
                    bytes = inputStream.read(buffer);
                    String receivedMessage = new String(buffer, 0, bytes);
                    handleReceivedMessage(receivedMessage);
                } catch (IOException e) {
                    mainHandler.post(() -> {
                        statusText.setText("Connection lost");
                        isConnected = false;
                        questionButton.setEnabled(false);
                    });
                    break;
                }
            }
        }

        public void write(String message) {
            try {
                outputStream.write(message.getBytes());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void sendQuestion() {
        if (!isConnected) {
            Toast.makeText(this, "Not connected to anyone!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get a random question (you'll integrate with your existing activities)
        String[] questions = {
                "Q:ANIMAL|What animal says 'Woof'?|Dog|Cat|Bird|Fish",
                "Q:ANIMAL|Which animal has a long neck?|Giraffe|Elephant|Lion|Zebra",
                "Q:COLOR|What color is the sun?|Yellow|Red|Blue|Green",
                "Q:COLOR|What color are bananas?|Yellow|Red|Blue|Green"
        };

        String randomQuestion = questions[(int)(Math.random() * questions.length)];
        connectedThread.write(randomQuestion);

        // Show the question locally too
        showQuestionDialog(randomQuestion);
    }

    private void handleReceivedMessage(String message) {
        mainHandler.post(() -> {
            if (message.startsWith("Q:")) {
                // Received a question from opponent
                showQuestionDialog(message);
            } else if (message.startsWith("ANS:")) {
                // Received opponent's answer
                String answer = message.substring(4);
                Toast.makeText(this, "Opponent answered: " + answer, Toast.LENGTH_SHORT).show();
            } else if (message.startsWith("SCORE:")) {
                String scoreStr = message.substring(6);
                opponentScore = Integer.parseInt(scoreStr);
                updateScoreDisplay();
            }
        });
    }

    private void showQuestionDialog(String questionData) {
        // Parse question format: "Q:TYPE|Question|Option1|Option2|Option3|Option4"
        String[] parts = questionData.split("\\|");
        if (parts.length < 6) return;

        String type = parts[0].substring(2); // Remove "Q:"
        String question = parts[1];
        String option1 = parts[2];
        String option2 = parts[3];
        String option3 = parts[4];
        String option4 = parts[5];

        // Create dialog with options
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("📚 Quiz Battle!")
                .setMessage(question)
                .setPositiveButton(option1, (dialog, which) -> checkAnswer(option1, type))
                .setNegativeButton(option2, (dialog, which) -> checkAnswer(option2, type))
                .setNeutralButton(option3, (dialog, which) -> checkAnswer(option3, type));

        // Add 4th option if needed (simpler: use custom layout or just 3 buttons)
        builder.show();
    }

    private void checkAnswer(String selectedAnswer, String type) {
        // For demo: Dog is correct for first question, Giraffe for second, Yellow for colors
        boolean isCorrect = false;

        if (type.equals("ANIMAL")) {
            if (selectedAnswer.equals("Dog") || selectedAnswer.equals("Giraffe")) {
                isCorrect = true;
            }
        } else if (type.equals("COLOR")) {
            if (selectedAnswer.equals("Yellow")) {
                isCorrect = true;
            }
        }

        if (isCorrect) {
            myScore++;
            Toast.makeText(this, "✅ Correct! +1 point", Toast.LENGTH_SHORT).show();
            connectedThread.write("SCORE:" + myScore);
        } else {
            Toast.makeText(this, "❌ Wrong answer!", Toast.LENGTH_SHORT).show();
        }

        updateScoreDisplay();

        // Check for winner
        if (myScore >= 5) {
            Toast.makeText(this, "🎉 YOU WIN THE BATTLE! 🎉", Toast.LENGTH_LONG).show();
            connectedThread.write("WIN:Host");
        } else if (opponentScore >= 5) {
            Toast.makeText(this, "😢 Opponent won... Try again!", Toast.LENGTH_LONG).show();
        }
    }

    private void updateScoreDisplay() {
        scoreText.setText("You: " + myScore + "  |  Opponent: " + opponentScore);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(receiver);
        } catch (Exception e) {
            // Already unregistered
        }
        if (connectedThread != null) {
            // Close connection
        }
    }
}