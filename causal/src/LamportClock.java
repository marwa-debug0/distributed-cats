public class LamportClock {

    private int time; // time go brrr....

    // jsut a helper function returns the max (i am not using Math.max cz its my code :)   )
    static int maxt(int a , int b){
        return (a>b)?a:b;
    }

    // basic constructor that starts the timer
    public LamportClock() {
        this.time = 0;
    }

    // increment in case of local events ( either triggered by the user or sending action)
    public synchronized void localEvent() {
        time++;
    }

    public synchronized int sendEvent() {
        time++;
        return time;
    }

    // update the timeer when we receive the event
    public synchronized int receiveEvent(int clock) {
        time = maxt(time, clock)+1; // lamport clock logique
    return time;
    }

    // getter
    public synchronized int getTime() {
        return time;
    }
}
