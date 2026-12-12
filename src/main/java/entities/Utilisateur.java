package entities;

public class Utilisateur {
    private Integer id;
    private String email;
    private String password;
    private Role role;
    public Utilisateur(String email,String password,Role role){
        this.email=email;
        this.password=password;
        this.role=role;
    }
    public Utilisateur(int id,String email,String password,Role role){
        this.id=id;
        this.email=email;
        this.password=password;
        this.role=role;
    }

    public boolean estAdmin(){
        if(role.equals(Role.Admin)){
            return true;
        }
        return false;
    }

    public String toString(){
        return email+" "+role.name();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

}
