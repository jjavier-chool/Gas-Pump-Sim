import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.File;

public class Hose extends Application {
    private ioPort port;
    private boolean connected = false;

    @Override
    public void start(Stage primaryStage) throws Exception {
        port = new ioPort(3);
        port.initAsServer();

        // Load images
        File file1 = new File("resources/hose.jpg");
        Image hoseDisconnected = new Image(file1.toURI().toString());
        File file2 = new File("resources/hose_attached.jpg");
        Image hoseConnected = new Image(file2.toURI().toString());

        ImageView imageView = new ImageView(hoseDisconnected);
        imageView.setFitWidth(1000);
        imageView.setFitHeight(700);
        imageView.setPreserveRatio(true);

        StackPane root = new StackPane(imageView);
        Scene scene = new Scene(root, 1000, 700);

        // 🔑 Clicking toggles connection state
        scene.setOnMouseClicked(e -> {
            if (!connected) {
                imageView.setImage(hoseConnected);
                connected = true;
                port.send("HOSE: CONNECTED");
            } else {
                imageView.setImage(hoseDisconnected);
                connected = false;
                port.send("HOSE: DISCONNECTED");
            }
        });

        primaryStage.setTitle("Hose");
        primaryStage.setScene(scene);
        primaryStage.show();

        new Thread(() -> {
            try {
                while (true) {
                    String msg = port.get();
                    if (msg != null) {
                        javafx.application.Platform.runLater(() -> {
                            System.out.println(msg + ":received\n");
                        });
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