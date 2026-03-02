package modules.user;

public class Staff extends User{

    public Staff(){
        super();
    }

    public Staff(String userId, String name, String email){
        super(userId, name, email);
    }

    @Override //override getUserType method as each class refers to a different type of booking
    public String getUserType(){
        return "Staff";
    }




}
