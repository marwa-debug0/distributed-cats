import java.util.concurrent.*;

public class TestCausal {
    public static void main(String[] args) throws Exception {
        BlockingQueue<Message> inbox = new LinkedBlockingQueue<>();
        ProcessorThread processor = new ProcessorThread(inbox,
                new VectorClock(3, 2)); //we are node 2
        processor.start();

        //node 1's reply arrives first
        inbox.add(new Message(1, new int[]{1, 1, 0}, "reply"));
        Thread.sleep(1000);
        System.out.println("now the question arrives :))");

        //node 0's question arrives after
        inbox.add(new Message(0, new int[]{1, 0, 0}, "question"));
        Thread.sleep(1000);
        processor.interrupt();
    }
}