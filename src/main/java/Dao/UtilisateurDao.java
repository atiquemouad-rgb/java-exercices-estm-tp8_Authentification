package Dao;

import Config.DbConnection;
import DBException.DbException;
import entities.Role;
import entities.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class UtilisateurDao implements UtilisateurRepostry{
    public Connection connection;
    public UtilisateurDao(){
        connection = DbConnection.getconnection();
    }

    public void create(Utilisateur u){
        String sql = "insert into User(email,password,role) values(?,?,?);";
        try {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, u.getEmail());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRole().name());

            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            while (rs.next()) {
                u.setId(rs.getInt(1));
            }

        } catch (Exception e) {
            throw new DbException("Erreur dans l'insertion");
        }
    }


    public void update(Utilisateur u){
        String sql = "Update user set email = ?, password = ? , role =? where id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1,u.getEmail());
            ps.setString(2,u.getPassword());
            ps.setString(3,u.getRole().name());
            ps.setInt(4,u.getId());

            if(ps.executeUpdate()==0){
                System.out.println("Modifiaction Echoue");
            }

        }catch (Exception e){
            throw new DbException("Echoue de update");
        }
    }
    public void save(Utilisateur u){
        if(u.getId()==null) {
            create(u);
        }else{
            update(u);
        }
    }

    @Override
    public Utilisateur findByEmail(String email) {
        String sql = "select * from User where email = ? ";
        try{
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1,email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()){
                return new Utilisateur(rs.getInt(1),rs.getString(2),rs.getString(3), Role.valueOf(rs.getString(4)));
            }
        }catch (Exception e){
            throw new DbException("erreur dans la selection");
        }

        return null;
    }
}


