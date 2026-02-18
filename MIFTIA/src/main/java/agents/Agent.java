package agents;

public abstract class Agent {
    protected String id;

    public Agent(String id){
        this.id = id;
    }

    public String getId(){
        return id;
    }

}
