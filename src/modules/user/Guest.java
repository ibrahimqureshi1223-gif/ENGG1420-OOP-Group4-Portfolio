package modules.user;

public class Guest extends User{

    public Guest(){
        super();
    }
    public Guest(String userId, String name, String email){
        super(userId, name, email);
    }

    @Override
    public String getUserType(){
        return "Guest";
    }


}
