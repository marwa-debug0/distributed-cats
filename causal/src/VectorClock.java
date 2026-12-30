public class VectorClock {
    private final int[] vc;
    private final int id;

    // just a helper function returns the max (i am not using Math.max cz its my code :)   )
    static int maxt(int a , int b){
        return (a>b)?a:b;
    }

    //  constructor that initialized the vars
    public VectorClock(int numNodes,int id) {
        this.vc = new int[numNodes];
        this.id=id;

    }

    // increment in case of local events , plus returning the vector clone since it
    // will be modified by others (and synchronized so its thread safe)

    public synchronized int[] sendEvent(){
        vc[id]++;
        return vc.clone();
    }

    // same here its just n receive there is no incrementing
    public synchronized void onReceive(int[] re_vc) {

        if(re_vc != null && re_vc.length == vc.length){

        for (int i = 0; i < vc.length ; i++) {
            vc[i] =maxt(vc[i], re_vc[i]);
        }

        }

        // empty message bybye

    }

    // this might be usefull for the delivery to get the vc and use it how ever we want
    public synchronized int[] getVc(){
        return vc.clone();
    }

}
