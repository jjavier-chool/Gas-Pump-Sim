public class Main {
    public static void main(String[] args) throws Exception {
        // Connect to devices (servers)
        ioPort screenPort = new ioPort(1);
        ioPort cardPort   = new ioPort(2);
        ioPort hosePort   = new ioPort(3);

        screenPort.initAsClient();
        cardPort.initAsClient();
        hosePort.initAsClient();

        // Wait for card
        String card = null;
        while (card == null) {
            card = cardPort.get();
            Thread.sleep(200);
        }
        System.out.println("Main got card: " + card);
        cardPort.send("approved");

        screenPort.send("SHOW_FUEL_SELECTION");

        String grade = null;
        while (grade == null) {
            grade = screenPort.get();
            Thread.sleep(200);
        }
        System.out.println("Main got grade: " + grade);

        String hoseMsg = null;
        while (hoseMsg == null) {
            hoseMsg = hosePort.get();
            Thread.sleep(200);
        }
        System.out.println("Hose is attached: " + hoseMsg);

        // Pump to be added here, just telling the hose for now
        hosePort.send("Pumping...");
        Thread.sleep(2000);
        hosePort.send("Done!");
    }
}