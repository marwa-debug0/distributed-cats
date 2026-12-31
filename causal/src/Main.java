import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.Arrays;
public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !args[0].matches("[0-2]")) {
            System.out.println("Usage : java -cp out Main <0|1|2>");
            return;
        }
        int id = Integer.parseInt(args[0]);

        // Topologie P2P : chaque nœud connaît tous les autres
        List<Node> nodes = List.of(
                new Node(0, "localhost", 5100),
                new Node(1, "localhost", 5101),
                new Node(2, "localhost", 5102));

        // a list of all the nodes except the current node
        List<Node> peers = new ArrayList<>();
        for (Node n : nodes) {
            if (n.id() != id) {
                peers.add(n);
            }
        }


        //  the two clocks
        VectorClock vc = new VectorClock(nodes.size(),id);
        LamportClock lc =new LamportClock();





        // File partagée entre le thread de réception et le thread de traitement
        BlockingQueue<Message> inbox = new LinkedBlockingQueue<>();
        ReceiverThread receiver = new ReceiverThread(nodes.get(id).port(), inbox);
        ProcessorThread processor = new ProcessorThread(inbox, vc);
        receiver.start();
        processor.start();

        System.out.println("Nœud " + id + " prêt. Tapez un message (quit pour sortir).");
        Scanner console = new Scanner(System.in, "UTF-8");
        while (console.hasNextLine()) {
            String text = console.nextLine();
            if (text.equals("quit")) break;
            processor.broadcast(id, peers, text); //broadcast the msg to all nodes
            /*int[] msgVc = vc.sendEvent(); // increments the vc (check the Vector clock class)
            int msgLc= lc.sendEvent(); // increments Lamport clock (check the Lamport clock class)

            Message msg = new Message(id, msgVc , text);

            System.out.println("[envoye] (VC="+ msg.encode()+ " | L="+msgLc+")"); // farewell
            for (Node n : nodes) {
                if (n.id() != id) NetworkClient.sendTo(n, msg.encode());
            }*/
        }
        receiver.shutdown();
        processor.interrupt();


    }
}
