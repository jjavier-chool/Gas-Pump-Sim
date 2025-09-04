import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.File;

public class CardReader extends Application {
    private ioPort port;
    private boolean cardInserted = false;

    @Override
    public void start(Stage primaryStage) throws Exception {
        port = new ioPort(2);
        port.initAsServer();

        // Load images
        File file1 = new File("resources/cardreader.jpg");
        Image idleImage = new Image(file1.toURI().toString());
        File file2 = new File("resources/cardreader_accept.jpg");
        Image acceptImage = new Image(file2.toURI().toString());
        File file3 = new File("resources/cardreader_reject.jpg");
        Image rejectImage = new Image(file3.toURI().toString());

        ImageView imageView = new ImageView(idleImage);
        imageView.setFitWidth(1000);
        imageView.setFitHeight(700);
        imageView.setPreserveRatio(true);

        StackPane root = new StackPane(imageView);
        Scene scene = new Scene(root, 1000, 700);

        // 🔑 Whole window is clickable
        scene.setOnMouseClicked(e -> {
            if (!cardInserted) {
                imageView.setImage(acceptImage);
                cardInserted = true;

                // Send message to Main
                port.send("CARD: 1234-5678");
            }
        });

        primaryStage.setTitle("Card Reader");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Listen for Main’s responses (optional — e.g., "Remove card")
        new Thread(() -> {
            try {
                while (true) {
                    String msg = port.get();
                    if (msg != null) {
                        if (msg.equalsIgnoreCase("RESET")) {
                            javafx.application.Platform.runLater(() -> {
                                imageView.setImage(idleImage);
                                cardInserted = false;
                            });
                        } else {
                            System.out.println(msg + ":received\n");
                            imageView.setImage(acceptImage);
                        }
                    }
                    Thread.sleep(200);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}