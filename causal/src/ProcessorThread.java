import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.function.Consumer;

/** Retire les messages de la file, un par un, et les traite. */
public class ProcessorThread extends Thread {
    private final BlockingQueue<Message> inbox;
    //private final Consumer<Message> onDeliver;
    private final List<Message> buffer = new ArrayList<>();
    private final VectorClock vc;
    private int[] delivered = new int[3];// we can change it later :)


    public ProcessorThread(BlockingQueue<Message> inbox, VectorClock vc) {
        super("processor");
        this.inbox = inbox;
        //this.onDeliver = onDeliver;
        this.vc = vc;
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                Message msg = inbox.take(); // attend si la file est vide
                synchronized (this){ // locking it cuz broadcast is synchro too with same key
                    buffer.add(msg);
                    checkBuffer(); // delivers * ready msg
                }
            }
        } catch (InterruptedException e) {
            // arrêt demandé : on sort de la boucle
        }
    }

    public synchronized void broadcast(int myId,List<Node> peers, String text){
        Message msg = new Message(myId, vc.sendEvent(), text); //associating node id , dependecies+ new event and a msg text to the msg created
        //onDeliver.accept(msg);
        print(msg);//delivering msg to the current node "to myslf"
        for(Node peer : peers){ // sending msg to other nodes \ curr_node
            NetworkClient.sendTo(peer,msg.encode());//encode() turns the msg into a line of text (0|1,0,0|cc)
        }
    }


    private boolean canDeliver(Message msg){
        int[] local = vc.getVc(); //copy of node clock
        for(int i = 0; i < local.length; i++){
            if(i == msg.sender()){ //curr_node is the sender
                if (msg.vc()[i] != local[i] + 1) return false; // sender 's own entry must be EXACTLY the next one

            } else if (msg.vc()[i] > local[i]) { // if sender has seen more msgs than u have , wait
                return false;
            }

        }
        return true;
    }

    private void checkBuffer(){
        boolean found = true;
        while(found){
            found = false;
            for (Message msg : new ArrayList<>(buffer)) { // a copy of buffer instead of using cuz we will edit it while reading it
                if(canDeliver(msg)){
                    buffer.remove(msg);
                    deliver(msg);
                    found = true;
                }
            }
        }
    }

    private void deliver(Message msg){
        vc.onReceive(msg.vc()); // for each node , keep the larger of my count and the msg's
        System.out.println("VC : "+ Arrays.toString(vc.getVc())); //printing new clock
        //onDeliver.accept(msg);//display msg
        print(msg); //KISS[Keep It Simple Stupid not the band :))]
    }
    private void print(Message msg) {
        System.out.println("[delivered] (VC=" + Arrays.toString(msg.vc()) + ") N" + msg.sender() + ": " + msg.payload());
    }
}
