package modules.user;

public class Student extends User{

    public Student() {//default constructor
        super();//no args, default
    }
    public Student(String userId, String name, String email){
        super(userId, name, email); //user attributes of super class

    }

    //------------------------------------------------------------------


    @Override
    public String getUserType(){
        return "Student";

    }

}//Class
