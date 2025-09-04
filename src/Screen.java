import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Screen extends Application {
    private ioPort port;
    private BorderPane root;
    private Label centerLabel;
    private String selectedFuel = null;

    @Override
    public void start(Stage primaryStage) throws Exception {
        port = new ioPort(1);
        port.initAsServer();

        root = new BorderPane();

        // --- Welcome Screen ---
        VBox welcomeBox = new VBox(10);
        Label welcomeTitle = new Label("Welcome!");
        welcomeTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label welcomeMsg = new Label("Use the card reader to begin your transaction.");
        welcomeMsg.setStyle("-fx-font-size: 14px; -fx-text-fill: white;");
        centerLabel = new Label("*");
        centerLabel.setStyle("-fx-font-size: 28px; -fx-text-fill: white;");

        welcomeBox.getChildren().addAll(welcomeTitle, welcomeMsg, centerLabel);
        welcomeBox.setAlignment(Pos.CENTER);
        root.setCenter(welcomeBox);

        root.setStyle("-fx-background-color: navy;");

        Scene scene = new Scene(root, 400, 300);
        primaryStage.setTitle("Pump Screen");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Background listener for messages from Main
        new Thread(() -> {
            try {
                while (true) {
                    String msg = port.get();
                    if (msg != null) {
                        if (msg.equalsIgnoreCase("SHOW_FUEL_SELECTION")) {
                            javafx.application.Platform.runLater(this::showFuelSelection);
                        }
                        // later: handle messages like "FUELING", "COMPLETE", etc.
                    }
                    Thread.sleep(200);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void showFuelSelection() {
        // Left-side fuel buttons
        VBox leftButtons = new VBox(15);
        Button regBtn = new Button("Regular");
        Button plusBtn = new Button("Plus");
        Button premBtn = new Button("Premium");
        leftButtons.getChildren().addAll(regBtn, plusBtn, premBtn);
        leftButtons.setAlignment(Pos.CENTER);

        // Right side empty (or could add other options later)
        VBox rightButtons = new VBox(15);
        rightButtons.setAlignment(Pos.CENTER);

        // Center instructions
        VBox centerBox = new VBox(15);
        Label prompt = new Label("Select Fuel Type:");
        prompt.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");
        Button confirmBtn = new Button("Confirm");
        centerBox.getChildren().addAll(prompt, confirmBtn);
        centerBox.setAlignment(Pos.CENTER);

        root.setLeft(leftButtons);
        root.setRight(rightButtons);
        root.setCenter(centerBox);

        // Style buttons
        String btnStyle = "-fx-min-width: 100px; -fx-min-height: 40px; -fx-font-size: 14px;";
        regBtn.setStyle(btnStyle);
        plusBtn.setStyle(btnStyle);
        premBtn.setStyle(btnStyle);
        confirmBtn.setStyle(btnStyle);

        // Fuel selection behavior
        regBtn.setOnAction(e -> selectedFuel = "Regular");
        plusBtn.setOnAction(e -> selectedFuel = "Plus");
        premBtn.setOnAction(e -> selectedFuel = "Premium");

        // Confirm button sends to Main
        confirmBtn.setOnAction(e -> {
            if (selectedFuel != null) {
                port.send("FUEL: " + selectedFuel);
                // Optional: return to idle/waiting state
                root.setLeft(null);
                root.setRight(null);
                Label done = new Label("Fuel type selected: " + selectedFuel);
                done.setStyle("-fx-font-size: 18px; -fx-text-fill: white;");
                root.setCenter(done);
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}