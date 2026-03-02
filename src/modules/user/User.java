package modules.user;

public class User {
    private String userId;
    private String name;
    private String email;

    public User(){
        //defualt constructor
        this.userId = "";
        this.name = "";
        this.email = "";

    }
    public User(String userId, String name, String email){
        //Constructor with inputs
        this.userId = userId;
        this.name = name;
        this.email = email;

    }

    //------------------------------------------------------------------
    //Getter and Setter Methods

    public String getUserId(){
        return this.userId;
    }

    public void setUserId(String userId){
        this.userId = userId;
    }

    public String getName(){
        return this.name;
    }

    public void setName(String name){
        this.name = name;
    }

    public String getEmail(){
        return this.email;
    }

    public void setEmail(String email){
        this.email = email;
    }

    //------------------------------------------------------------------
    //Additional methods

    public String getUserType(){
        //TODO implement user types
        return "Type";
    }

    public String getList(){
        return ("User ID: " + userId + " | Name: " + name + " | Email: " + email + " | User Type: " + getUserType());
    }



}//Class
